import { Component, EventEmitter, OnInit, Output, ViewChild, ElementRef } from '@angular/core';
import { FormElementEditWindow, FormElementSchema, FormulaMember } from '../../../../../../../models/form-schema';
import { MessageService, SelectItem } from 'primeng/api';
import { FormBuilderService } from '../../../../../../../services/form-builder.service';
import { filter } from 'rxjs/operators';
import { isNil } from 'lodash';
import { noop } from 'rxjs';
import { AddFromCalculatedMetricComponent } from '../../../../add-from-calculated-metric/add-from-calculated-metric.component';
import { LARGE, SMALL } from 'utils-lib';
import { WindowService, WindowConfigService } from 'window-lib';
import { TemplateService } from 'src/app/deliverables/services/template.service';
import { CrossFormulaComponent } from '../../../../add-cross-formula/cross-formula.component';
import { CrossFormula } from 'src/app/deliverables/models/cross-formula';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { NotificationStatusEnum } from 'models-lib';

@Component({
  selector: 'app-decimal-edit-window',
  templateUrl: './decimal-edit-window.component.html',
  styleUrls: ['./decimal-edit-window.component.css'],
})
export class DecimalEditWindowComponent implements OnInit, FormElementEditWindow {
  data: { schema: FormElementSchema; templateSchema: FormElementSchema; containerSchema: FormElementSchema };
  @Output() closeEvent: EventEmitter<void> = new EventEmitter();
  @Output() dataChangeEvent: EventEmitter<FormElementSchema> = new EventEmitter();
  unitNatureList: SelectItem[] = [
    { label: 'Currency', value: 'currency' },
    { label: 'Other Unit', value: 'unit' },
  ];
  suggestionUnitList: any[] = [];
  decimalParameters: { currencies: any[]; units: any[] } = { currencies: [], units: [] };
  filteredUnitListSuggestions: SelectItem[] = [];
  isSaveBtnClicked: boolean = false;
  valid = true;
  suggestionList: { key: string; label: string }[];
  crossFormulaSuggestionList: { key: string; label: string }[] = [];
  @ViewChild('editWindowDecimal', { static: true }) editWindowDecimal: any;
  @ViewChild('exemple') exemple: ElementRef;
  constructor(
    private formBuilderService: FormBuilderService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private templateService: TemplateService,
    private globalMessageService: GlobalMessageService,
  ) {}

  ngOnInit() {
    this.initInvestorOptions();
    !isNil(this.data.schema.visible)
      ? (this.data.schema.visible = this.data.schema.visible.toString())
      : noop();
    this.formBuilderService
      .extractDecimalParameters()
      .asObservable()
      .pipe(filter((parameters) => !isNil(parameters)))
      .subscribe((parameters) => {
        this.decimalParameters = parameters;
        this.refreshSuggestions();
      });
    this.editWindowDecimal.control.markAsUntouched();
    this.editWindowDecimal.control.markAsPristine();
    this.suggestionList = this.extractSuggestionListFromTemplateSchema(this.data.templateSchema);
    this.sortSuggestions();
    this.getCrossFormulaList();
  }
  cancel() {
    this.closeEvent.emit();
  }
  save() {
    this.isSaveBtnClicked = true;
    this.clearUnitValueIfCurrency();
    this.checkForCrossFormula({ which: 9 });
    setTimeout(() => {
      if (this.editWindowDecimal.form.valid && this.validate().response && this.valid) {
        if (!isNil(this.data.schema.properties.formula))
          this.data.schema.properties.formula.formulaMembers = this.extractDependenciesKey(
            this.data.schema.properties.formula.formulaExpression,
          );
        this.dataChangeEvent.emit(this.data.schema);
        this.closeEvent.emit();
      }
    }, 200);
  }

  clearUnitValueIfCurrency() {
    if (this.data.schema.properties.unit?.nature === 'currency') {
      this.data.schema.properties.unit.value = null;
    }
  }

  handleHasUnitButtonChange($event: any) {
    $event
      ? (this.data.schema.properties.unit = { nature: 'currency', isMutable: false, value: null })
      : (this.data.schema.properties.unit = null);
    this.refreshSuggestions();
  }
  search($event: any) {
    let aux: any[] = [];
    this.suggestionUnitList
      .filter((type) => type.value.toLowerCase().includes($event.query))
      .map((typ) => {
        aux.push(typ);
      });
    this.filteredUnitListSuggestions = [...aux];
  }
  refreshSuggestions() {
    if (this.data.schema.properties.unit != null) {
      this.data.schema.properties.unit.nature == 'currency'
        ? (this.suggestionUnitList = this.decimalParameters.currencies.map((currency) => {
            return { id: currency.id, value: currency.name };
          }))
        : (this.suggestionUnitList = this.decimalParameters.units.map((unit) => {
            return { id: unit.id, value: unit.value };
          }));
      this.data.schema.properties.unit.nature == 'currency'
        ? (this.data.schema.properties.unit.isMutable = false)
        : noop();
      this.editWindowDecimal.control.markAsUntouched();
      this.editWindowDecimal.control.markAsPristine();
    }
  }

  sortSuggestions() {
    this.suggestionList
      .filter((element) => this.isSubString(element.label))
      .map((suggestion) => {
        this.suggestionList.push(this.suggestionList.splice(this.suggestionList.indexOf(suggestion), 1)[0]);
      });
  }

  isSubString(suggestion: string): boolean {
    return this.suggestionList.some(
      (element) => element.label != suggestion && element.label.indexOf(suggestion) != -1,
    );
  }

  getCrossFormulaList() {
    this.templateService.getCrossFormulaList().subscribe((res) => {
      res.map((element) => {
        this.crossFormulaSuggestionList.push({ key: element.id, label: element.identifier });
      });
    });
  }

  checkForCrossFormula($event) {
    if ($event.which == 9) {
      if (!isNil(this.data.schema.properties.formula)) {
        const { startIndices, endIndices } = this.extractCrossFormulaIndices(
          this.data.schema.properties.formula.formulaExpression,
        );
        startIndices.forEach((startIndex) => {
          const endIndex = this.data.schema.properties.formula.formulaExpression.indexOf(')', startIndex);
          const crossFormulaIdentifier = this.data.schema.properties.formula.formulaExpression.substring(
            startIndex + '$CrossFormula('.length,
            endIndex,
          );
          if (crossFormulaIdentifier != '' && startIndex >= 0) {
            this.templateService.getCrossFormulaByIdentifier(crossFormulaIdentifier).subscribe((res) => {
              if (res != null) {
                this.valid = true;
              } else {
                if (startIndex >= 0) {
                  this.valid = false;
                  this.windowService
                    .openWindow(
                      CrossFormulaComponent,
                      { crossFormula: new CrossFormula(crossFormulaIdentifier) },
                      this.windowConfigService.createConfig(SMALL, 'Add New Cross Formula'),
                    )
                    .then((window) =>
                      window.onDataChange.subscribe((crossFormula: CrossFormula) => {
                        this.templateService.saveCrossFormula(crossFormula).subscribe((res) => {
                          this.globalMessageService.customNotificationPopupGenerator(
                            NotificationStatusEnum.Success,
                            'CrossFormula had been saved successfully',
                            'Success',
                          );
                        });
                      }),
                    );
                }
              }
            });
          }
        });
      }
    }
  }

  setIsCrossFormula() {
    var cross = false;
    const el = this.exemple.nativeElement as HTMLInputElement;
    el.selectionStart;
    for (let i = el.selectionStart - 2; i >= 0; i--) {
      if (el.value[i] == ')') break;
      if (el.value[i] == '(' && el.value.substring(i - 15, i + 1) == '$CrossFormula(') {
        cross = true;
      }
    }
    return cross;
  }

  findChoices(searchText: string) {
    var displayedSuggestions: any;
    const cross = this.setIsCrossFormula();
    if (!cross) {
      displayedSuggestions = this.suggestionList
        .map((suggestion) => suggestion.label)
        .filter((item) => item.toLowerCase().includes(searchText.toLowerCase()));
      displayedSuggestions.push('--- Add Cross Formula ---');
      return displayedSuggestions;
    }

    displayedSuggestions = this.crossFormulaSuggestionList
      .map((suggestion) => suggestion.label)
      .filter((item) => item.toLowerCase().includes(searchText.toLowerCase()));
    return displayedSuggestions;
  }

  getChoiceLabel(choice: any) {
    return choice == '--- Add Cross Formula ---' ? '$CrossFormula()' : ` ${choice} `;
  }

  setCursor(choice: any) {
    const element = this.exemple.nativeElement as HTMLInputElement;
    if (choice.choice == '--- Add Cross Formula ---') {
      element.setSelectionRange(element.value.length - 1, element.value.length - 1);
    }
    element.value = element.value.replace(/\s/g, '');
  }

  validate(): { response: boolean; message?: string } {
    if (!isNil(this.data.schema.properties.formula)) {
      let formula: string = this.data.schema.properties.formula.formulaExpression;
      const prefix = '\\$CrossFormula\\(',
        suffix = '\\)',
        regex = new RegExp(`${prefix}[a-z0-9\\d\\-_\\s]*${suffix}`, 'gi');
      formula = formula.replace(regex, '1');
      this.suggestionList
        .sort((a, b) => b.label.length - a.label.length)
        .map((suggestion) => {
          let despecializedLabel = suggestion.label;
          despecializedLabel = despecializedLabel.replace('[', '\\[');
          despecializedLabel = despecializedLabel.replace(']', '\\]');
          despecializedLabel = despecializedLabel.replace('(', '\\(');
          despecializedLabel = despecializedLabel.replace(')', '\\)');
          despecializedLabel = despecializedLabel.replace('+', '\\+');
          despecializedLabel = despecializedLabel.replace('-', '\\-');
          despecializedLabel = despecializedLabel.replace('/', '\\/');
          despecializedLabel = despecializedLabel.replace('*', '\\*');
          const regex = new RegExp(despecializedLabel, 'g');
          formula = formula.replace(regex, '1');
        });
      try {
        if (new RegExp(/1{2,}/).test(formula)) {
          throw new Error('Mal formatted expression');
        } else if (!formula.replace(/\s/g, '').length) {
          throw new Error('Expression is empty');
        }
        eval(formula);
        return { response: true };
      } catch (error) {
        return { response: false, message: `Invalid formula:  ${error.message}` };
      }
    } else return { response: true };
  }

  private extractSuggestionListFromTemplateSchema(templateSchema: FormElementSchema) {
    let suggestionTempList: any[] = [];
    templateSchema.components.map((fieldsetSchema) =>
      fieldsetSchema.components
        .filter((schema) => schema.type == 'DECIMAL')
        .map((schema) =>
          suggestionTempList.push({
            suggestion: { key: schema.key, label: schema.label },
            indicatorGroupLabel: fieldsetSchema.label,
          }),
        ),
    );
    let result: any[] = [];
    suggestionTempList.forEach((suggestion) => {
      if (!this.isUniqueSuggestion(suggestion.suggestion.label, suggestionTempList)) {
        result.push({
          key: suggestion.suggestion.key,
          label: `${suggestion.indicatorGroupLabel} ${suggestion.suggestion.label}`,
        });
      } else {
        result.push({ key: suggestion.suggestion.key, label: suggestion.suggestion.label });
      }
    });
    return result;
  }

  private isUniqueSuggestion(label: string, suggestionTempList: any[]) {
    return suggestionTempList.filter((suggestion) => suggestion.suggestion.label == label).length == 1;
  }

  private initInvestorOptions() {
    if (isNil(this.data.schema.investor)) {
      this.data.schema.investor = { visible: false, keyMetric: false };
    }
    if (isNil(this.data.schema.investor.visible)) {
      this.data.schema.investor.visible = false;
    }
    if (isNil(this.data.schema.investor.keyMetric)) {
      this.data.schema.investor.keyMetric = false;
    }
    this.data.schema.investor.visible = this.data.schema.investor.visible.toString();
    this.data.schema.investor.keyMetric = this.data.schema.investor.keyMetric.toString();
  }

  private extractCrossFormulaIndices(formula: string) {
    let startIndices: any[] = [],
      endIndices: any[] = [];
    startIndices = getIndicesOfCross('$CrossFormula(', formula, false);
    startIndices.forEach((startIndex) => {
      endIndices.push();
    });
    return { startIndices, endIndices };
  }

  private extractDependenciesKey(formulaExpression: string): FormulaMember[] {
    let formulaMembers: FormulaMember[] = [];
    formulaExpression = this.addCrossFormulaAsDependecies(formulaExpression, formulaMembers);
    this.suggestionList
      .sort((a, b) => b.label.length - a.label.length)
      .map((suggestion) => {
        if (formulaExpression.includes(suggestion.label)) {
          formulaExpression = formulaExpression.replace(suggestion.label, '1');
          formulaMembers.push(suggestion);
        }
      });
    return formulaMembers;
  }
  private addCrossFormulaAsDependecies(formulaExpression: string, formulaMembers: FormulaMember[]) {
    let formulaExpressionMask = formulaExpression;
    let startIndex = formulaExpressionMask.indexOf('$CrossFormula('),
      endIndex = formulaExpressionMask.indexOf(')', startIndex);
    while (startIndex != -1 && endIndex != -1) {
      const key = formulaExpressionMask.substring(startIndex, endIndex + 1);
      const label = formulaExpressionMask.substring(startIndex + '$CrossFormula('.length, endIndex);
      formulaMembers.push({ key, label });
      formulaExpressionMask = formulaExpressionMask.replace(key, '1');
      startIndex = formulaExpressionMask.indexOf('$CrossFormula(');
      endIndex = formulaExpressionMask.indexOf(')', startIndex);
    }
    return formulaExpressionMask;
  }
}

function getIndicesOfCross(searchStr, str, caseSensitive): any[] {
  const searchStrLen = searchStr.length;
  if (searchStrLen == 0) {
    return [];
  }
  let startIndex = 0,
    index,
    indices = [];
  if (!caseSensitive) {
    str = str.toLowerCase();
    searchStr = searchStr.toLowerCase();
  }
  while ((index = str.indexOf(searchStr, startIndex)) > -1) {
    indices.push(index);
    startIndex = index + searchStrLen;
  }
  return indices;
}
