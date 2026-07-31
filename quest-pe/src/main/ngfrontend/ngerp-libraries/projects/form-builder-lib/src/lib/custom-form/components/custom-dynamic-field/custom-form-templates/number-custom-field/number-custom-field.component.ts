import { Component, Input } from '@angular/core';
import { CustomField, CustomFieldValue, SingularValue } from 'models-lib';
import { Subject } from 'rxjs';
import { isNil } from 'lodash';

@Component({
  selector: 'app-number-custom-field',
  templateUrl: './number-custom-field.component.html',
  styleUrls: ['./number-custom-field.component.css'],
})
export class NumberCustomFieldComponent {
  @Input() fieldInfo: CustomField;
  @Input() submitted: boolean;
  @Input() isDisabled: boolean = false;
  @Input() returnedValue: CustomFieldValue;
  @Input() isMandatoryOverview: boolean;
  customFieldOutput = new Subject<any>();
  numberValue: number = null;

  constructor() {}

  _fieldValue: CustomFieldValue;

  get fieldValue(): CustomFieldValue {
    return this._fieldValue;
  }

  @Input()
  set fieldValue(value: CustomFieldValue) {
    if (value) {
      this._fieldValue = value;
      this.returnedValue.values = this._fieldValue.values;
      if (this.returnedValue.values.length > 0) {
        this.numberValue = this.returnedValue.values[0].value
          ? Number(this.returnedValue.values[0].value) //because Number(null) returns 0;
          : null;
      } else {
        this.numberValue = null;
      }
    }
  }

  sendData(event: number) {
    this.numberValue = event;
    if (this.returnedValue.values.length > 0) {
      this.returnedValue.values[0].value = !isNil(event) ? event.toString() : null;
    } else {
      this.returnedValue.values.push({
        value: !isNil(event) ? event.toString() : null,
      } as SingularValue);
    }

    this.customFieldOutput.next(this.returnedValue);
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }
}
