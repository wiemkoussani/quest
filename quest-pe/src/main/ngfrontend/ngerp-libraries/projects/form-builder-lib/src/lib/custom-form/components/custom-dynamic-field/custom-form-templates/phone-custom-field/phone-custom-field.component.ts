import { Component, Input } from '@angular/core';
import { CustomField, CustomFieldValue, SingularValue } from 'models-lib';
import { Subject } from 'rxjs';

@Component({
  selector: 'app-phone-custom-field',
  templateUrl: './phone-custom-field.component.html',
  styleUrls: ['./phone-custom-field.component.css'],
})
export class PhoneCustomFieldComponent {
  @Input() fieldInfo: CustomField;
  @Input() submitted: boolean;
  @Input() isDisabled: boolean = false;
  @Input() returnedValue: CustomFieldValue;
  @Input() isMandatoryOverview: boolean;

  @Input()
  set fieldValue(value: CustomFieldValue) {
    if (value) {
      this._fieldValue = value;
      this.returnedValue.values = this._fieldValue.values;
      this.phoneValue = this.returnedValue.values.length > 0 ? this.returnedValue.values[0].value : null;
    }
  }

  get fieldValue(): CustomFieldValue {
    return this._fieldValue;
  }

  _fieldValue: CustomFieldValue;
  customFieldOutput = new Subject<any>();
  phoneValue: string;

  constructor() {}

  sendData(event) {
    if (this.returnedValue.values.length > 0) {
      this.returnedValue.values[0].value = event;
    } else {
      this.returnedValue.values.push({
        value: event,
      } as SingularValue);
    }
    this.customFieldOutput.next(this.returnedValue);
  }
}
