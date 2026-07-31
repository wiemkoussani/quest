import { Component, ElementRef, EventEmitter, OnInit, Output, ViewChild } from '@angular/core';
import { DecimalSchema, FormElementSchema, FormulaMember } from '../../../../models/form-schema';
import { LARGE, SMALL } from 'utils-lib';
import { WindowService, WindowConfigService } from 'window-lib';
import { CrossFormulaComponent } from '../add-cross-formula/cross-formula.component';
import { TemplateService } from '../../../../services/template.service';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { CrossFormula } from '../../../../models/cross-formula';

@Component({
  selector: 'app-add-from-calculated-metric',
  templateUrl: './add-from-calculated-metric.component.html',
  styleUrls: ['./add-from-calculated-metric.component.css'],
})
export class AddFromCalculatedMetricComponent implements OnInit {
  @ViewChild('calculatedMetricForm', { static: true }) calculatedMetricForm: any;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  @ViewChild('exemple') exemple: ElementRef;
  crossFormulaSuggestionList: { key: string; label: string; id: number }[] = [];
  data: {
    calculatedMetric: DecimalSchema;
    suggestionList: { key: string; label: string; id: number }[];
    existentLabel?: string[];
  } = { calculatedMetric: null, suggestionList: [], existentLabel: [] };
  calculatedDecimal = new DecimalSchema(0, 'New calculated metric', true);
  isSaveBtnClicked: boolean = false;
  valid = true;
  constructor(
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private templateService: TemplateService,
    private globalMessageService: GlobalMessageService,
  ) {}

  ngOnInit() {
    if (this.data.calculatedMetric == null) {
      let initLabel = `New calculated metric`;
      let index = 1;
      while (this.data.existentLabel.some((existentLabel) => initLabel == existentLabel)) {
        initLabel = `New calculated metric ${index}`;
        index++;
      }
      this.calculatedDecimal = new DecimalSchema(0, initLabel, true);
    } else {
      this.calculatedDecimal = this.data.calculatedMetric;
    }

    this.calculatedMetricForm.control.markAsUntouched();
    this.calculatedMetricForm.control.markAsPristine();
    this.sortSuggestions();
    this.getCrossFormulaList();
  }
  getCrossFormulaList() {
    this.templateService.getCrossFormulaList().subscribe((res) => {
      res.map((element) => {
        this.crossFormulaSuggestionList.push({ key: element.id, label: element.identifier, id: element.id });
      });
      console.log(this.crossFormulaSuggestionList);
    });
  }
  sortSuggestions() {
    this.data.suggestionList
      .filter((element) => this.isSubString(element.label))
      .map((suggestion) => {
        this.data.suggestionList.push(
          this.data.suggestionList.splice(this.data.suggestionList.indexOf(suggestion), 1)[0],
        );
      });
  }

  isSubString(suggestion: string): boolean {
    return this.data.suggestionList.some(
      (element) => element.label != suggestion && element.label.indexOf(suggestion) != -1,
    );
  }

  findChoices(searchText: string) {
    var displayedSuggestions: any;
    const cross = this.setIsCrossFormula();
    if (!cross) {
      displayedSuggestions = this.data.suggestionList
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

  validate(): { response: boolean; message?: string } {
    let formula: string = this.calculatedDecimal.properties.formula.formulaExpression;
    const prefix = '\\$CrossFormula\\(',
      suffix = '\\)',
      regex = new RegExp(`${prefix}[a-z0-9\\d\\-_\\s]*${suffix}`, 'gi');
    formula = formula.replace(regex, '1');
    this.data.suggestionList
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
      console.log({ formula });
      return { response: false, message: `Invalid formula:  ${error.message}` };
    }
  }

  save() {
    this.isSaveBtnClicked = true;
    this.checkForCrossFormula({ which: 9 });
    setTimeout(() => {
      if (this.calculatedMetricForm.form.valid && this.validate().response && this.valid) {
        this.calculatedDecimal.properties.formula.formulaMembers = this.extractDependenciesKey(
          this.calculatedDecimal.properties.formula.formulaExpression,
        );
        this.dataChangeEvent.emit(this.calculatedDecimal);
        this.closeEvent.emit();
      }
    }, 200);
  }
  cancel() {
    this.closeEvent.emit();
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
  setCursor(choice: any) {
    const element = this.exemple.nativeElement as HTMLInputElement;
    if (choice.choice == '--- Add Cross Formula ---') {
      element.setSelectionRange(element.value.length - 1, element.value.length - 1);
    }

    console.log(element.value);
  }

  private extractDependenciesKey(formulaExpression: string): FormulaMember[] {
    let formulaMembers: FormulaMember[] = [];
    formulaExpression = this.addCrossFormulaAsDependecies(formulaExpression, formulaMembers);
    this.data.suggestionList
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
      const label = formulaExpressionMask.substring(startIndex + '$CrossFormula('.length, endIndex).trim();
      const id = this.crossFormulaSuggestionList.find((cross) => cross.label == label).id;
      formulaMembers.push({ key, label, id });
      console.log({ formulaExpressionMask });
      console.log({ key });
      formulaExpressionMask = formulaExpressionMask.replace(key, '1');
      startIndex = formulaExpressionMask.indexOf('$CrossFormula(');
      endIndex = formulaExpressionMask.indexOf(')', startIndex);
      console.log({ startIndex });
      console.log({ endIndex });
    }
    return formulaExpressionMask;
  }

  checkForCrossFormula($event) {
    if ($event.which == 9) {
      const { startIndices, endIndices } = this.extractCrossFormulaIndices(
        this.calculatedDecimal.properties.formula.formulaExpression,
      );
      startIndices.forEach((startIndex) => {
        const endIndex = this.calculatedDecimal.properties.formula.formulaExpression.indexOf(')', startIndex);
        const crossFormulaIdentifier = this.calculatedDecimal.properties.formula.formulaExpression
          .substring(startIndex + '$CrossFormula('.length, endIndex)
          .trim();
        if (crossFormulaIdentifier != '' && startIndex >= 0) {
          this.templateService.getCrossFormulaByIdentifier(crossFormulaIdentifier).subscribe((res) => {
            if (res != null) {
              this.valid = true;
              console.log('cross formula exist!');
            } else {
              if (startIndex >= 0) {
                this.valid = false;
                this.windowService
                  .openWindowDeprecated(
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

  private extractCrossFormulaIndices(formula: string) {
    let startIndices: any[] = [],
      endIndices: any[] = [];
    startIndices = getIndicesOf('$CrossFormula(', formula, false);
    startIndices.forEach((startIndex) => {
      endIndices.push();
    });
    return { startIndices, endIndices };
  }
}
function getIndicesOf(searchStr, str, caseSensitive): any[] {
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
