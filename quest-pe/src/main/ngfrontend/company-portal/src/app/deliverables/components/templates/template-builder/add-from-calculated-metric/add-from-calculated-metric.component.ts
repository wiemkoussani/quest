import { Component, EventEmitter, OnInit, Output, ViewChild } from '@angular/core';
import { DecimalSchema, FormulaMember } from '../../../../models/form-schema';

@Component({
  selector: 'app-add-from-calculated-metric',
  templateUrl: './add-from-calculated-metric.component.html',
  styleUrls: ['./add-from-calculated-metric.component.css'],
})
export class AddFromCalculatedMetricComponent implements OnInit {
  @ViewChild('calculatedMetricForm', { static: true }) calculatedMetricForm: any;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  data: { suggestionList: { key: string; label: string }[]; existentLabel?: string[] } = {
    suggestionList: [],
    existentLabel: [],
  };
  calculatedDecimal = new DecimalSchema(0, 'New calculated metric', true);
  isSaveBtnClicked: boolean = false;
  constructor() {}

  ngOnInit() {
    let initLabel = `New calculated metric`;
    let index = 1;
    while (this.data.existentLabel.some((existentLabel) => initLabel == existentLabel)) {
      initLabel = `New calculated metric ${index}`;
      index++;
    }
    this.calculatedDecimal = new DecimalSchema(0, initLabel, true);
    this.calculatedMetricForm.control.markAsUntouched();
    this.calculatedMetricForm.control.markAsPristine();
  }
  findChoices(searchText: string) {
    return this.data.suggestionList
      .map((suggestion) => suggestion.label)
      .filter((item) => item.toLowerCase().includes(searchText.toLowerCase()));
  }
  getChoiceLabel(choice: any) {
    return ` ${choice} `;
  }
  validate(): { response: boolean; message?: string } {
    let formula: string = this.calculatedDecimal.properties.formula.formulaExpression;
    this.data.suggestionList.map((suggestion) => {
      let regex = new RegExp(suggestion.label, 'g');
      formula = formula.replace(regex, '1');
    });
    try {
      if (new RegExp(/1{2,}/).test(formula)) {
        throw new Error('Mal formatted expression');
      } else if (!formula.replace(/\s/g, '').length) {
        throw new Error('Expression is empty');
      }
      eval(formula);
      // console.log('valid Formula',this.formControlValue);
      return { response: true };
    } catch (error) {
      // console.log('error', error.message);
      return { response: false, message: `Invalid formula:  ${error.message}` };
    }
  }
  save() {
    this.isSaveBtnClicked = true;
    if (this.calculatedMetricForm.form.valid && this.validate().response) {
      this.calculatedDecimal.properties.formula.formulaMembers = this.extractDependenciesKey(
        this.calculatedDecimal.properties.formula.formulaExpression,
      );
      this.dataChangeEvent.emit(this.calculatedDecimal);
      this.closeEvent.emit();
    }
  }
  cancel() {
    this.closeEvent.emit();
  }
  private extractDependenciesKey(formulaExpression: string): FormulaMember[] {
    return this.data.suggestionList.filter((suggestion) => formulaExpression.includes(suggestion.label));
  }
}
