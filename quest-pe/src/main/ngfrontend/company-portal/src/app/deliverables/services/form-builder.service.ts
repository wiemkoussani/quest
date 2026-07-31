import { ComponentRef, Injectable, OnInit, Type, ViewContainerRef } from '@angular/core';
import {
  FormElement,
  FormElementSchema,
  FormElementWrapper,
  DecimalSchema,
  SelectionSchema,
  TextSchema,
  YesNoSchema,
  DateSchema,
  FormSchema,
} from '../models/form-schema';
import { EditWrapperComponent } from '../components/templates/template-builder/edit-wrapper/edit-wrapper.component';

import { isNil, isUndefined } from 'lodash';
import { MetricTagComponent } from '../components/templates/template-builder/elements/leafs/metric-tag/metric-tag.component';

import { TemplateService } from './template.service';
import { BehaviorSubject, Subscription } from 'rxjs';
import { filter } from 'rxjs/operators';
import { ConfirmationDialogService } from 'window-lib';
import { LazyLoadService } from '../../utils/services/lazy-load.service';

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

  constructor(
    private moduleLoadService: LazyLoadService,
    private confirmationDialogService: ConfirmationDialogService,
    private templateService: TemplateService,
  ) {}

  ngOnInit(): void {}
  public async renderOneBuildingMode(
    schema: FormElementSchema,
    containerSchema: FormElementSchema,
    containerRef: ViewContainerRef,
    containerMap: Map<string, Type<FormElement>>,
  ): Promise<ComponentRef<FormElement>> {
    return this.moduleLoadService.loadModule(EditWrapperComponent).then(() => {
      const { editWrapperComponentRef, componentRef } = this.createEditableComponent(
        containerRef,
        containerMap,
        schema,
      );
      const isContainerElement = !isUndefined(componentRef.instance.schema.components);
      isContainerElement
        ? (editWrapperComponentRef.instance.componentRef = componentRef)
        : (editWrapperComponentRef.instance.componentRef = this.wrapIntoMetricTagComponent(
            componentRef,
            editWrapperComponentRef,
          ));
      editWrapperComponentRef.instance.childViewContainerRef.insert(
        editWrapperComponentRef.instance.componentRef.hostView,
      );
      editWrapperComponentRef.instance.onComponentRefDestruction.subscribe(() => {
        if (componentRef.instance.schema.type == 'DECIMAL') {
          const { response, formula } = FormBuilderService.isDependency(
            componentRef.instance.schema.key,
            this.templateSchema,
          );
          if (response) {
            this.confirmationDialogService.displayAlertModal(
              `${componentRef.instance.schema.label} is used in ${formula}'s formula. Must delete formula first.`,
            );
          } else {
            FormBuilderService.componentRefDestructionHandler(containerSchema, componentRef, editWrapperComponentRef);
          }
        } else {
          FormBuilderService.componentRefDestructionHandler(containerSchema, componentRef, editWrapperComponentRef);
        }
      });
      return componentRef;
    });
  }
  public renderAllBuildingMode(
    containerSchema: FormElementSchema,
    containerRef: ViewContainerRef,
    containerMap: Map<string, Type<FormElement>>,
  ) {
    containerSchema.components.map((schema: FormElementSchema) => {
      let potentialTemplateSchema = containerSchema;
      this.renderOneBuildingMode(schema, containerSchema, containerRef, containerMap).then((attachedComponentRef) => {
        const isContainerElement = !isUndefined(schema.components);
        if (isContainerElement) {
          this.templateSchema = potentialTemplateSchema;
          attachedComponentRef.instance.templateSchema = potentialTemplateSchema;
          const containerSchema = schema;
          const containerRef = attachedComponentRef.instance.viewContainerRef;
          const containerMap = attachedComponentRef.instance.stringToComponentTypeMap;
          this.renderAllBuildingMode(containerSchema, containerRef, containerMap);
        }
      });
    });
  }
  public renderAll(
    containerSchema: FormElementSchema,
    containerRef: ViewContainerRef,
    containerMap: Map<string, Type<FormElement>>,
    displayMode?: string,
  ): Map<string, FormElement> {
    const response = new Map<string, any>();
    containerSchema.components.map((schema: FormElementSchema) => {
      const schemaKeyToComponentInstanceMap = this.renderOne(
        schema,
        containerSchema,
        containerRef,
        containerMap,
        displayMode,
      );
      schemaKeyToComponentInstanceMap.forEach((value, key) => response.set(key, value));
    });
    this.schemaKeyToFormElementMap = response;
    return response;
  }
  public renderOne(
    templateElementSchema: FormElementSchema,
    containerSchema: FormElementSchema,
    containerRef: ViewContainerRef,
    containerMap: Map<string, Type<FormElement>>,
    displayMode?: string,
  ): Map<string, FormElement> {
    let schemaKeyToComponentInstanceMap = new Map<string, any>();
    const componentFactory = this.moduleLoadService.cfr.resolveComponentFactory(
      containerMap.get(templateElementSchema.type),
    );
    const componentRef = containerRef.createComponent(componentFactory);
    componentRef.instance.schema = templateElementSchema;
    if (!isNil(displayMode)) {
      var displayParts: string[] = displayMode.split('_');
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
        componentRef.instance.onInput.subscribe(() => this.calculateDecimals(containerSchema));
        if (componentRef.instance.schema.properties.hasUnit) {
          this.setDecimalElementProperties(componentRef);
        }
      }
    }
    const isContainerElement = !isUndefined(templateElementSchema.components);
    if (isContainerElement) {
      if (componentRef.instance.schema.type != 'root') componentRef.instance.elementService.hasScroll = false;
      // @ts-ignore
      componentRef.instance.renderMode = true;
      const containerSchema = templateElementSchema;
      const containerRef = componentRef.instance.viewContainerRef;
      const containerMap = componentRef.instance.stringToComponentTypeMap;
      schemaKeyToComponentInstanceMap = this.renderAll(containerSchema, containerRef, containerMap, displayMode);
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
          componentRef.instance.parameters =
            componentRef.instance.schema.properties.unit.nature == 'currency'
              ? parameters.currencies.map((currency) => {
                  return { id: currency.id, value: currency.name };
                })
              : parameters.units.map((unit) => {
                  return { id: unit.id, value: unit.value };
                });
          if (componentRef.instance.schema.properties.hasUnit) {
            const parameter = componentRef.instance.parameters.find(
              (parameter) => parameter.id == componentRef.instance.schema.properties.unit.value.id,
            );
            componentRef.instance.schema.properties.unit.value = isUndefined(parameter)
              ? componentRef.instance.schema.properties.unit.value
              : parameter;
          }
          if (
            componentRef.instance.schema.properties.hasUnit &&
            isUndefined(componentRef.instance.value._unit) &&
            componentRef.instance.schema.properties.unit.isMutable
          ) {
            componentRef.instance.value._unit = componentRef.instance.schema.properties.unit.value;
          }
          subscriptions.unsubscribe();
        }),
    );
  }

  private calculateDecimals(containerSchema: FormElementSchema) {
    const formulaKeysFormat = this.extractKeyToFormulaKeysFormatMap();
    formulaKeysFormat.forEach((formula, key) => {
      if (!this.schemaKeyToFormElementMap.get(key).value._mutated) {
        let formulaWithValues = formula;
        const formulaMembers = this.schemaKeyToFormElementMap.get(key).schema.properties.formula.formulaMembers;
        formulaMembers.map(
          (formulaMember) =>
            (formulaWithValues = formulaWithValues.replace(
              new RegExp(formulaMember.key, 'g'),
              this.schemaKeyToFormElementMap.get(formulaMember.key).value._value,
            )),
        );
        console.log(formulaWithValues);
        this.schemaKeyToFormElementMap.get(key).value._value = eval(formulaWithValues);
      }
    });
  }

  private extractKeyToFormulaKeysFormatMap() {
    const formulaKeyToFormulaExpKeysFormatMap: Map<string, string> = new Map<string, string>();
    this.schemaKeyToFormElementMap.forEach((value, key) => {
      const decimalComponent = value;
      if (decimalComponent.schema.type == 'DECIMAL' && decimalComponent.schema.properties.hasFormula) {
        let formulaKeysFormat = decimalComponent.schema.properties.formula.formulaExpression;
        decimalComponent.schema.properties.formula.formulaMembers.map(
          (formulaMember) =>
            (formulaKeysFormat = formulaKeysFormat.replace(new RegExp(formulaMember.label, 'g'), formulaMember.key)),
        );
        formulaKeyToFormulaExpKeysFormatMap.set(decimalComponent.schema.key, formulaKeysFormat);
      }
    });
    return formulaKeyToFormulaExpKeysFormatMap;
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
    submission = submission.substring(0, submission.lastIndexOf(','));
    submission += '}';
    return submission;
  }
  public bindSubmissionStringToTemplateElement(submissionString: string, keyToInstanceMap: Map<string, FormElement>) {
    const submission = JSON.parse(submissionString);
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
        console.log({ API_CALL: parameters });
        this.decimalParametersBehaviorSubject.next(parameters);
      });
    }
    return this.decimalParametersBehaviorSubject;
  }

  private static componentRefDestructionHandler(
    containerSchema: FormElementSchema,
    componentRef: ComponentRef<FormElement>,
    editWrapperComponentRef: ComponentRef<FormElementWrapper>,
  ) {
    const index = containerSchema.components.indexOf(componentRef.instance.schema);
    containerSchema.components.splice(index, 1);
    editWrapperComponentRef.instance.componentRef.destroy();
    editWrapperComponentRef.destroy();
  }
  public static isDependency(
    componentKey: string,
    templateSchema: FormElementSchema,
  ): { response: boolean; formula: string } {
    console.log({ templateSchema });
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
        formulaDependencies.push({ key: formulaMember.key, label: formulaMember.label }),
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
  private wrapIntoMetricTagComponent(componentRef: ComponentRef<FormElement>, editWrapperComponentRef) {
    const metricTagComponentRef = this.moduleLoadService.cfr
      .resolveComponentFactory(MetricTagComponent)
      .create(editWrapperComponentRef.injector);
    metricTagComponentRef.instance._componentRef = componentRef;
    return metricTagComponentRef;
  }
  private createEditableComponent(
    containerRef: ViewContainerRef,
    containerMap: Map<string, Type<FormElement>>,
    templateElementSchema: FormElementSchema,
  ) {
    const editWrapperFactory = this.moduleLoadService.cfr.resolveComponentFactory(EditWrapperComponent);
    const editWrapperComponentRef = containerRef.createComponent(editWrapperFactory);
    const componentFactory = this.moduleLoadService.cfr.resolveComponentFactory(
      containerMap.get(templateElementSchema.type),
    );
    const componentRef = componentFactory.create(editWrapperComponentRef.injector);
    componentRef.instance.schema = templateElementSchema;
    return { editWrapperComponentRef, componentRef };
  }

  setTemplateSchema(templateSchema: FormSchema) {
    this.templateSchema = templateSchema;
  }
}
