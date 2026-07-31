import { Component, Input } from '@angular/core';
import { CustomField, CustomFieldValue, FieldOption, SingularValue } from 'models-lib';
import { Subject } from 'rxjs';
import { LanguageService } from 'utils-lib';

@Component({
  selector: 'app-multi-select-custom-field',
  templateUrl: './multi-select-custom-field.component.html',
  styleUrls: ['./multi-select-custom-field.component.css'],
})
export class MultiSelectCustomFieldComponent {
  @Input() fieldInfo: CustomField;
  @Input() submitted: boolean;
  @Input() isDisabled: boolean = false;
  @Input() returnedValue: CustomFieldValue;
  @Input() isMandatoryOverview: boolean;

  @Input()
  set fieldValue(value: CustomFieldValue) {
    if (value) {
      this._fieldValue = value;
      this.selectedOptions = this.searchSelectedOptions();
    }
  }

  get fieldValue(): CustomFieldValue {
    return this._fieldValue;
  }

  _fieldValue: CustomFieldValue;
  customFieldOutput = new Subject<any>();
  filteredSuggestions: any[] = [];
  selectedOptions: FieldOption[] = [];

  constructor(private languageService: LanguageService) {}

  get lang(): string {
    return this.languageService.lang;
  }
  search($event: any) {
    let aux: any[] = [];
    const query: string = $event.query.toLowerCase();
    this.fieldInfo.options
      .filter((option) =>
        (this.lang === 'fr' ? option.frenchOptionName : option.optionName).toLowerCase().includes(query.toLowerCase()),
      )
      .map((optName) => aux.push(optName));

    this.filteredSuggestions = [...aux];
  }

  searchSelectedOptions(): FieldOption[] {
    const selectIds: number[] = this.fieldValue.values.map((val) => Number(val.value));

    const optionsList: FieldOption[] = this.fieldInfo.options;
    const result: FieldOption[] = [];
    for (let option of optionsList) {
      if (selectIds.includes(option.id)) {
        result.push(option);
      }
    }
    return result;
  }

  sendData(event: FieldOption[]) {
    if (event !== null) {
      this.returnedValue.values = event.map((opt) => ({ value: opt.id.toString() } as SingularValue));
      this.customFieldOutput.next(this.returnedValue);
    }
  }
}
