import { Component, Input } from '@angular/core';
import { CustomField, CustomFieldValue, SingularValue } from 'models-lib';
import { Subject } from 'rxjs';

@Component({
  selector: 'app-text-custom-field',
  templateUrl: './text-custom-field.component.html',
  styleUrls: ['./text-custom-field.component.css'],
})
export class TextCustomFieldComponent {
  @Input() submitted: boolean;
  @Input() fieldInfo: CustomField;
  @Input() returnedValue: CustomFieldValue;
  @Input() isMandatoryOverview: boolean;
  @Input() isDisabled: boolean = false;

  @Input()
  set fieldValue(value: CustomFieldValue) {
    if (value) {
      this._fieldValue = value;
      this.returnedValue.values = this._fieldValue.values;
      this.textValue = this.returnedValue.values.length > 0 ? this.returnedValue.values[0].value : null;
    }
  }

  get fieldValue(): CustomFieldValue {
    return this._fieldValue;
  }

  _fieldValue: CustomFieldValue;
  customFieldOutput = new Subject<any>();
  textValue: string;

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
