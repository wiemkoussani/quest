import { Component, Input } from '@angular/core';
import { CustomField, CustomFieldValue, SingularValue } from 'models-lib';
import { Subject } from 'rxjs';

@Component({
  selector: 'app-calendar-custom-field',
  templateUrl: './calendar-custom-field.component.html',
  styleUrls: ['./calendar-custom-field.component.css'],
})
export class CalendarCustomFieldComponent {
  @Input() fieldInfo: CustomField;
  @Input() submitted: boolean;
  @Input() isDisabled: boolean = false;
  @Input() returnedValue: CustomFieldValue;
  @Input() isMandatoryOverview: boolean;
  customFieldOutput = new Subject<any>();
  dateValue: Date;

  constructor() {}

  _fieldValue: CustomFieldValue;

  get fieldValue(): CustomFieldValue {
    return this._fieldValue;
  }

  @Input()
  set fieldValue(value: CustomFieldValue) {
    if (value) {
      this._fieldValue = value;
      this.returnedValue.values = value.values;
      this.dateValue = value.values.length > 0 ? new Date(Number(value.values[0].value)) : null;
    }
  }

  sendData(event: Date) {
    //this.dateValue.getTime()-this.dateValue.getTimezoneOffset()*60000
    if (event) {
      const dateInMilliseconds: number = event.getTime() - event.getTimezoneOffset() * 60000;
      if (this.returnedValue.values.length > 0) {
        this.returnedValue.values[0].value = dateInMilliseconds.toString();
      } else {
        this.returnedValue.values.push({
          value: dateInMilliseconds.toString(),
        } as SingularValue);
      }
    } else {
      if (this.returnedValue.values.length > 0) {
        this.returnedValue.values = [];
      }
    }
    this.customFieldOutput.next(this.returnedValue);
  }
}
