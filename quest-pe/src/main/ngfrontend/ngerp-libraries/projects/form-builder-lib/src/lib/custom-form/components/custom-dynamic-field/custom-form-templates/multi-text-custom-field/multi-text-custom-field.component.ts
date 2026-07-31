import { Component, Input } from '@angular/core';
import { CustomField, CustomFieldValue, SingularValue } from 'models-lib';
import { Subject } from 'rxjs';

@Component({
  selector: 'app-multi-text-custom-field',
  templateUrl: './multi-text-custom-field.component.html',
  styleUrls: ['./multi-text-custom-field.component.css'],
})
export class MultiTextCustomFieldComponent {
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
      this.inputList = this.returnedValue.values.length > 0 ? this.returnedValue.values : [];
    }
  }

  get fieldValue(): CustomFieldValue {
    return this._fieldValue;
  }

  _fieldValue: CustomFieldValue;
  customFieldOutput = new Subject<any>();
  newText: string = '';
  cache: string;
  inputList: SingularValue[] = [];

  constructor() {}

  sendData() {
    this.returnedValue.values = this.inputList;
    this.customFieldOutput.next(this.returnedValue);
  }

  updateCache(val, index) {
    this.cache = val;
    if (val == '') this.delete(index);
  }

  updateValue(index) {
    this.inputList[index].value = this.cache;
    this.sendData();
  }

  addText(val) {
    if (val != '') {
      this.inputList.push({ value: val } as SingularValue);
      this.newText = '';
      this.sendData();
    }
  }

  delete(index) {
    this.inputList.splice(index, 1);
    this.sendData();
  }
}
