import { Injectable, OnInit, Type, ViewContainerRef } from '@angular/core';
import {
  DateSchema,
  DecimalSchema,
  FormElement,
  FormElementSchema,
  FormSchema,
  FormulaMember,
  SelectionSchema,
  TextSchema,
  YesNoSchema,
} from '../models/form-schema';
import { ModuleLoadService } from '../../utils/services/module-load.service';
import { isNil, isUndefined } from 'lodash';
import { ConfirmationDialogService } from 'window-lib';
import { TemplateService } from './template.service';
import { BehaviorSubject, forkJoin, from, Observable, Subscription } from 'rxjs';
import { filter, map, mergeMap, switchMap, tap } from 'rxjs/operators';
import { SubmissionAtPeriod } from '../models/submission-at-period';
import { MetricService } from './metric-service.service';

@Injectable({
  providedIn: 'root',
})
export class FormBuilderService implements OnInit {
  private schemaKeyToFormElementMap: Map<string, FormElement>;
  private decimalParametersBehaviorSubject: BehaviorSubject<{ currencies: any[]; units: any[] }> = new BehaviorSubject<{
    currencies: any[];
    units: any[];
  }>(null);
  private templateSchema: FormElementSchema;
  private companyId: number;
  private category: string;
  private template: string;
  private templateInstanceId: number;

  constructor(
    private moduleLoadService: ModuleLoadService,
    private confirmationDialogService: ConfirmationDialogService,
    private templateService: TemplateService,
    private metricService: MetricService,
  ) {}

  ngOnInit(): void {}

  public async renderAll(
    isEmptyValue: boolean,
    containerSchema: FormElementSchema,
    containerRef: ViewContainerRef,
    containerMap: Map<string, Type<FormElement>>,
    displayMode?: string,
    sourceDate?: Date,
    calculateDecimalsDeps?: any,
  ): Promise<Map<string, FormElement>> {
    console.log(`------------------------------------> ${sourceDate}`);
    const response = new Map<string, any>();
    await Promise.all(
    containerSchema.components.map(async (schema: FormElementSchema) => {
      const schemaKeyToComponentInstanceMap = await this.renderOne(
        isEmptyValue,
        schema,
        containerSchema,
        containerRef,
        containerMap,
        displayMode,
        sourceDate,
        calculateDecimalsDeps,
      )
      schemaKeyToComponentInstanceMap.forEach((value, key) => response.set(key, value));
    }));
    this.schemaKeyToFormElementMap = response;
    return response;
  }

  public async renderOne(
    isEmptyValue: boolean,
    templateElementSchema: FormElementSchema,
    containerSchema: FormElementSchema,
    containerRef: ViewContainerRef,
    containerMap: Map<string, Type<FormElement>>,
    displayMode?: string,
    sourceDate?: Date,
    calculateDecimalsDeps?: { metricTemplateInstanceId: number; submissionAtPeriod: SubmissionAtPeriod },
  ): Promise<Map<string, FormElement>> {
    let schemaKeyToComponentInstanceMap = new Map<string, any>();
    await this.moduleLoadService.loadModule(containerMap.get(templateElementSchema.type))
      const componentFactory = this.moduleLoadService.cfr.resolveComponentFactory(
        containerMap.get(templateElementSchema.type),
      );
      const componentRef = containerRef.createComponent(componentFactory);
      componentRef.instance.schema = templateElementSchema;
      if (!isNil(displayMode)) {
        const displayParts: string[] = displayMode.split('_');
        if (templateElementSchema.type == 'FIELDSET') {
          componentRef.instance.isHalf = displayParts[0].indexOf('HALF') != -1;
          componentRef.instance.isFull = displayParts[0].indexOf('FULL') != -1;
        } else {
          componentRef.instance.isHalf = displayParts[1].indexOf('HALF') != -1;
          componentRef.instance.isFull = displayParts[1].indexOf('FULL') != -1;
        }
      }
      const isLeafElement = isUndefined(templateElementSchema.components);
      if (isLeafElement) {
        schemaKeyToComponentInstanceMap.set(componentRef.instance.schema.key, componentRef.instance);
        if (componentRef.instance.schema.type == 'DECIMAL') {
          componentRef.instance.onInput.subscribe(() => {
            componentRef.instance.data = isEmptyValue;
            calculateDecimalsDeps.submissionAtPeriod.submission = this.generateSubmissionStringFromTemplateElements(
              this.schemaKeyToFormElementMap,
            );
            this.calculateDecimals(
              'par element',
              this.companyId,
              this.category,
              this.template,
              this.templateInstanceId,
              calculateDecimalsDeps.submissionAtPeriod,
            );
          });
          if (componentRef.instance.schema.properties.hasUnit) {
            this.setDecimalElementProperties(componentRef);
          }
        }
      }
      const isContainerElement = !isUndefined(templateElementSchema.components);
      if (isContainerElement) {
        if (componentRef.instance.schema.type != 'root') {
          componentRef.instance.elementService.hasScroll = false;
        }
        // @ts-ignore
        componentRef.instance.renderMode = true;
        const containerSchema = templateElementSchema;
        const containerRef = componentRef.instance.viewContainerRef;
        const containerMap = componentRef.instance.stringToComponentTypeMap;
        schemaKeyToComponentInstanceMap = await this.renderAll(
          isEmptyValue,
          containerSchema,
          containerRef,
          containerMap,
          displayMode,
          sourceDate,
          calculateDecimalsDeps,
        );
      }
    return schemaKeyToComponentInstanceMap;
  }

  private setDecimalElementProperties(componentRef) {
    let subscriptions: Subscription = new Subscription();
    subscriptions.add(
      this.extractDecimalParameters()
        .asObservable()
        .pipe(filter((parameters) => !isNil(parameters)))
        .subscribe((parameters) => {
          if (componentRef.instance.schema.properties.unit.nature == 'currency') {
            componentRef.instance.parameters = parameters.currencies.map((currency) => {
              return { id: currency.id, value: currency.name };
            });
          } else {
            componentRef.instance.parameters = parameters.units.map((unit) => {
              return { id: unit.id, value: unit.value };
            });
          }
          if (componentRef.instance.schema.properties.hasUnit) {
            const parameter = componentRef.instance.parameters.find(
              (parameter) => parameter.id == componentRef.instance.schema.properties.unit.value.id,
            );
            componentRef.instance.schema.properties.unit.value = isUndefined(parameter)
              ? componentRef.instance.schema.properties.unit.value
              : parameter;
            if (
              isUndefined(componentRef.instance.value._unit) &&
              componentRef.instance.schema.properties.unit.isMutable
            ) {
              componentRef.instance.value._unit = componentRef.instance.schema.properties.unit.value;
            }
          }
          subscriptions.unsubscribe();
        }),
    );
  }

  public calculateDecimals(
    _context: string,
    companyId: number,
    category: string,
    template: string,
    templateInstanceId: number,
    submissionAtPeriod: SubmissionAtPeriod,
  ) {
    this.category = category;
    this.companyId = companyId;
    this.template = template;
    this.templateInstanceId = templateInstanceId;
    console.log({ submissionAtPeriod });
    this.metricService.calculateMetrics(companyId, category, template,templateInstanceId, submissionAtPeriod).subscribe((submission) => {
      this.bindSubmissionStringToTemplateElement(JSON.stringify(submission), this.schemaKeyToFormElementMap);
    });
  }

  private evaluateFormula(formula, formulaKey) {
    const _caretReplace = function (_s) {
      if (_s.indexOf('^') > -1) {
        let tab = [];
        let powfunc = 'Math.pow';
        let joker = '___joker___';
        while (_s.indexOf('(') > -1) {
          _s = _s.replace(/(\([^\(\)]*\))/g, (m, t) => {
            tab.push(t);
            return joker + (tab.length - 1);
          });
        }

        tab.push(_s);
        _s = joker + (tab.length - 1);
        while (_s.indexOf(joker) > -1) {
          _s = _s.replace(new RegExp(`${joker}(\\d+)`, 'g'), (m, d) => {
            return tab[d].replace(/(\w*)\^(\w*)/g, `${powfunc}($1,$2)`);
          });
        }
      }
      return _s;
    };
    if (formula == null) return null;
    let formulaWithValues: string = formula;
    const sortedFormulaMembers = this.schemaKeyToFormElementMap
      .get(formulaKey)
      .schema.properties.formula.formulaMembers.sort((a, b) => b.label.length - a.label.length);

    if (
      sortedFormulaMembers
        .filter((formulaMember) => formulaMember.key.indexOf('CrossFormula') == -1)
        .some((formulaMember) => this.schemaKeyToFormElementMap.get(formulaMember.key).value._value == null)
    ) {
      return null;
    }
    sortedFormulaMembers
      .filter((formulaMember) => formulaMember.key.indexOf('CrossFormula') == -1)
      .map((formulaMember) => {
        formulaWithValues = formulaWithValues.replace(
          new RegExp(formulaMember.key, 'g'),
          this.schemaKeyToFormElementMap.get(formulaMember.key).value._value,
        );
      });
    console.log({ exe: formulaWithValues });
    let res;
    try {
      res = eval(_caretReplace(formulaWithValues));
    } catch {
      res = null;
    }
    return res;
  }

  private async extractKeyToFormulaKeysFormatMap(companyId: number, sourceDate: Date) {
    const formulaKeyToFormulaExpKeysFormatMap: Map<string, string> = new Map<string, string>();
    await this.schemaKeyToFormElementMap.forEach(async (value, key) => {
      const decimalComponent: FormElement = value;
      let isFormula = decimalComponent.schema.type == 'DECIMAL' && decimalComponent.schema.properties.hasFormula;
      if (isFormula) {
        let formulaKeysFormat: string = decimalComponent.schema.properties.formula.formulaExpression;
        const sortedFormulaMembers = decimalComponent.schema.properties.formula.formulaMembers.sort(
          (a, b) => b.label.length - a.label.length,
        );
        console.log(JSON.parse(JSON.stringify(sortedFormulaMembers)));
        this.evaluateCrossFormulaMembers(formulaKeysFormat, sortedFormulaMembers, companyId, sourceDate).then(
          (formulaKeysFormat) => {
            console.log({ formulaKeysFormat: JSON.parse(JSON.stringify(formulaKeysFormat)) });
            if (formulaKeysFormat == null) formulaKeyToFormulaExpKeysFormatMap.set(decimalComponent.schema.key, null);
            else {
              const sortedFormulaMembers = decimalComponent.schema.properties.formula.formulaMembers.sort(
                (a, b) => b.label.length - a.label.length,
              );
              sortedFormulaMembers.map((formulaMember) => {
                let isNotCrossFormula = formulaMember.key.indexOf('CrossFormula') == -1;
                if (isNotCrossFormula) {
                  formulaKeysFormat = formulaKeysFormat.replace(
                    new RegExp(this.despecialize(formulaMember.label), 'g'),
                    formulaMember.key,
                  );
                }
              });
              formulaKeyToFormulaExpKeysFormatMap.set(decimalComponent.schema.key, formulaKeysFormat);
            }

            let isNotMutated = !this.schemaKeyToFormElementMap.get(decimalComponent.schema.key).value._mutated;
            if (isNotMutated) {
              let res = this.evaluateFormula(formulaKeysFormat, decimalComponent.schema.key);
              if (res != null) {
                this.schemaKeyToFormElementMap.get(decimalComponent.schema.key).value._value = res;
              }
            }
          },
        );
      }
    });
  }
  public metricSchemaFactory(reportingFormat: string, index: number) {
    switch (reportingFormat) {
      case 'DECIMAL':
        return new DecimalSchema(index);
      case 'SELECTION':
        return new SelectionSchema(index);
      case 'TEXT':
        return new TextSchema(index);
      case 'YES_NO':
        return new YesNoSchema(index);
      case 'DATE':
        return new DateSchema(index);
      default:
        return null;
    }
  }

  public generateSubmissionStringFromTemplateElements(keyToInstanceMap: Map<string, FormElement>): string {
    let submission: string = '{';
    keyToInstanceMap.forEach((instance: FormElement, key: string) => {
      const valueString: string = isUndefined(instance.value) ? null : JSON.stringify(instance.value);
      const key_value = `"${key}": ${valueString}, `;
      submission += key_value;
    });
    if (submission.length != 1) submission = submission.substring(0, submission.lastIndexOf(','));
    console.log('creatttttttttio', submission);
    submission += '}';
    return submission;
  }

  public bindSubmissionStringToTemplateElement(submissionString: string, keyToInstanceMap: Map<string, FormElement>) {
    const submission = JSON.parse(submissionString);
    console.log({ keyToInstanceMap });
    keyToInstanceMap.forEach((instance, key) => {
      if (!isNil(submission[key])) {
        instance.schema.type == 'DATE'
          ? (instance.value = new Date(submission[key]))
          : (instance.value = submission[key]);
      }
    });
  }

  public extractDecimalParameters(): BehaviorSubject<{ currencies: any[]; units: any[] }> {
    if (
      isNil(this.decimalParametersBehaviorSubject.getValue()) &&
      this.decimalParametersBehaviorSubject.observers.length == 0
    ) {
      this.templateService.getDecimalParameters().subscribe((parameters) => {
        this.decimalParametersBehaviorSubject.next(parameters);
      });
    }
    return this.decimalParametersBehaviorSubject;
  }

  public static isDependency(
    componentKey: string,
    templateSchema: FormElementSchema,
  ): { response: boolean; formula: string } {
    const containerFormulasDependencies: { key: string; label: string; formula?: string }[] = [];
    let allDecimalSchemaInTemplate: FormElementSchema[] = [];
    templateSchema.components.forEach((fieldsetSchema) => {
      fieldsetSchema.components
        .filter((metricSchema) => metricSchema.type === 'DECIMAL' && metricSchema.properties.hasFormula)
        .forEach((calculatedDecimalSchema) => allDecimalSchemaInTemplate.push(calculatedDecimalSchema));
    });
    allDecimalSchemaInTemplate.map((calculatedDecimalSchema) => {
      const formulaDependencies: { key: string; label: string; formula?: string }[] = [];
      calculatedDecimalSchema.properties.formula.formulaMembers.map((formulaMember) =>
        formulaDependencies.push({
          key: formulaMember.key,
          label: formulaMember.label,
        }),
      );
      formulaDependencies.map((formulaDependency) => {
        formulaDependency.formula = calculatedDecimalSchema.label;
        containerFormulasDependencies.push(formulaDependency);
      });
    });
    const dependency = containerFormulasDependencies.find((dependency) => dependency.key == componentKey);
    return !isUndefined(dependency) == true
      ? { response: true, formula: dependency.formula }
      : { response: false, formula: '' };
  }

  setTemplateSchema(templateSchema: FormSchema) {
    this.templateSchema = templateSchema;
  }

  setCompanyId(id: number) {
    this.companyId = id;
  }

  private despecialize(despecializedLabel: string): string {
    let result = despecializedLabel;
    const specialInputs = ['(', ')', '[', ']', '+', '-', '*', '/', '$'];
    specialInputs.map((input) => {
      const arr: string[] = result.split(input);
      result = arr.join(`\\${input}`);
    });
    return result;
  }

  private evaluateCrossFormulaMembers(
    formulaKeysFormat: string,
    sortedFormulaMembers: FormulaMember[],
    companyId: number,
    sourceDate: Date,
  ): Promise<string> {
    const crossFormulaValueCalls = [];
    const crossFormulaMembers = sortedFormulaMembers.filter(
      (formulaMember) => formulaMember.key.indexOf('CrossFormula') !== -1,
    );
    crossFormulaMembers.map((formulaMember) => {
      const identifier = formulaMember.label;
      // crossFormulaValueCalls.push(this.templateService.getCrossFormulaValue({
      //     crossFormulaIdentifier: identifier,
      //     companyId: companyId,
      //     sourceDate: sourceDate
      // }));
    });
    let hasAtLeastOneCrossFormula = crossFormulaValueCalls.length > 0;
    if (hasAtLeastOneCrossFormula) {
      return new Promise<string>((resolve, reject) => {
        forkJoin(crossFormulaValueCalls)
          .subscribe(
            (arr) => {
              arr.map((res: any) => {
                if (res.value == null) {
                  formulaKeysFormat = null;
                } else {
                  if (formulaKeysFormat != null) {
                    console.log({ resValue: res.value });
                    formulaKeysFormat = formulaKeysFormat.replace(
                      new RegExp(this.despecialize(res.identifier), 'gi'),
                      res.value,
                    );
                    console.log({ formulaKeysFormat });
                  }
                }
              });
            },
            (err) => {
              resolve(null);
            },
          )
          .add(() => resolve(formulaKeysFormat));
      });
    }
    return new Promise<string>((resolve) => resolve(formulaKeysFormat));
  }
}
