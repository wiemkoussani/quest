import { Component, Input } from '@angular/core';
import { CustomField, CustomFieldValue, SingularValue } from 'models-lib';
import { Subject } from 'rxjs';
import { LanguageService } from 'utils-lib';

@Component({
  selector: 'app-checkbox-custom-field',
  templateUrl: './checkbox-custom-field.component.html',
  styleUrls: ['./checkbox-custom-field.component.css'],
})
export class CheckboxCustomFieldComponent {
  @Input() fieldInfo: CustomField;
  @Input() submitted: boolean;
  @Input() isDisabled: boolean = false;
  @Input() returnedValue: CustomFieldValue;

  @Input()
  set fieldValue(value: CustomFieldValue) {
    if (value) {
      this._fieldValue = value;
      this.returnedValue.values = value.values;
      this.checked = value.values.length > 0 ? value.values[0].value === 'true' : false;
    }
  }

  get fieldValue(): CustomFieldValue {
    return this._fieldValue;
  }

  _fieldValue: CustomFieldValue;
  customFieldOutput = new Subject<any>();
  checked: boolean = false;

  constructor(private languageService: LanguageService) {}
  get lang(): string {
    return this.languageService.lang;
  }
  sendData(event) {
    if (this.returnedValue.values.length > 0) {
      this.returnedValue.values[0].value = String(event);
    } else {
      this.returnedValue.values.push({
        value: String(event),
      } as SingularValue);
    }
    this.customFieldOutput.next(this.returnedValue);
  }
}
