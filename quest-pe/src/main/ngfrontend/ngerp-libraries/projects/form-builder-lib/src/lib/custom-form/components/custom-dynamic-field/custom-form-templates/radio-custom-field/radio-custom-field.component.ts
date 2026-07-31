import { Component, Input } from '@angular/core';
import { CustomField, CustomFieldValue, FieldOption, SingularValue } from 'models-lib';
import { Subject } from 'rxjs';
import { LanguageService } from 'utils-lib';

@Component({
  selector: 'app-radio-custom-field',
  templateUrl: './radio-custom-field.component.html',
  styleUrls: ['./radio-custom-field.component.css'],
})
export class RadioCustomFieldComponent {
  @Input() fieldInfo: CustomField;
  @Input() submitted: boolean;
  @Input() isDisabled: boolean = false;
  @Input() returnedValue: CustomFieldValue;
  @Input() isMandatoryOverview: boolean;
  customFieldOutput = new Subject<any>();
  selectedOption: FieldOption;

  constructor(private languageService: LanguageService) {}
  get lang(): string {
    return this.languageService.lang;
  }
  _fieldValue: CustomFieldValue;

  get fieldValue(): CustomFieldValue {
    return this._fieldValue;
  }

  @Input()
  set fieldValue(value: CustomFieldValue) {
    if (value) {
      this._fieldValue = value;
      this.initValues();
    }
  }

  sendData(option: FieldOption) {
    if (option !== null) {
      this.selectedOption = option;
      if (this.returnedValue.values.length > 0) {
        this.returnedValue.values[0].value = this.selectedOption.id.toString();
      } else {
        this.returnedValue.values.push({
          value: this.selectedOption.id.toString(),
        } as SingularValue);
      }
      this.customFieldOutput.next(this.returnedValue);
    }
  }

  searchOptionById() {
    const optId = this.fieldValue.values.length > 0 ? Number(this.fieldValue.values[0].value) : null;
    if (optId != null) {
      for (let option of this.fieldInfo.options) {
        if (optId === option.id) {
          return option;
        }
      }
    }
    return null;
  }

  initValues() {
    this.selectedOption = this.searchOptionById();
    //this would be null in 2 cases:
    //1- the user did not pick an option before.
    //2- the user deleted the picked option from the FormBuilder (value exists but does not match any existing option)
    if (this.selectedOption !== null) {
      this.returnedValue.values = this.fieldValue.values;
    }
  }
}
