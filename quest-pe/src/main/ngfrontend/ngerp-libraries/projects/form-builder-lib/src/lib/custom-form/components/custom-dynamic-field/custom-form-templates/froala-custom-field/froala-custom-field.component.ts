import { Component, Input } from '@angular/core';
import { CustomField, CustomFieldValue, SingularValue } from 'models-lib';
import { Subject } from 'rxjs';

@Component({
  selector: 'app-froala-custom-field',
  templateUrl: './froala-custom-field.component.html',
  styleUrls: ['./froala-custom-field.component.css'],
})
export class FroalaCustomFieldComponent {
  @Input() fieldInfo: CustomField;
  @Input() submitted: boolean;
  @Input() isDisabled: boolean = false;
  @Input() returnedValue: CustomFieldValue;
  @Input() isMandatoryOverview: boolean;
  customFieldOutput = new Subject<any>();
  froalaValue: string;

  _fieldValue: CustomFieldValue;

  get fieldValue(): CustomFieldValue {
    return this._fieldValue;
  }

  @Input()
  set fieldValue(value: CustomFieldValue) {
    if (value) {
      this._fieldValue = value;
      this.returnedValue.values = this._fieldValue.values;
      this.froalaValue = this.returnedValue.values.length > 0 ? this.returnedValue.values[0].value : null;
    }
  }

  constructor() {}

  sendData() {
    this.customFieldOutput.next(this.returnedValue);
  }

  handleFroalaOutput(event: any) {
    if (this.returnedValue.values.length > 0) {
      this.returnedValue.values[0].value = event;
    } else {
      this.returnedValue.values.push({
        value: event,
      } as SingularValue);
    }
    this.sendData();
  }
}
