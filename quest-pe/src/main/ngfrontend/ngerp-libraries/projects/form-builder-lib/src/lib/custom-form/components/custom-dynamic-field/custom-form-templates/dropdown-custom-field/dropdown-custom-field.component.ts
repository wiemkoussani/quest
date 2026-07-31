import { Component, Input } from '@angular/core';
import { CustomField, CustomFieldValue, FieldOption, SingularValue } from 'models-lib';
import { Subject } from 'rxjs';

@Component({
  selector: 'app-dropdown-custom-field',
  templateUrl: './dropdown-custom-field.component.html',
  styleUrls: ['./dropdown-custom-field.component.css'],
})
export class DropdownCustomFieldComponent {
  @Input() fieldInfo: CustomField;
  @Input() submitted: boolean;
  @Input() isDisabled: boolean = false;
  @Input() returnedValue: CustomFieldValue;
  @Input() isMandatoryOverview: boolean;
  lang = 'en';

  @Input()
  set fieldValue(value: CustomFieldValue) {
    if (value) {
      this._fieldValue = value;
      this.initValues();
    }
  }

  get fieldValue(): CustomFieldValue {
    return this._fieldValue;
  }

  _fieldValue: CustomFieldValue;

  customFieldOutput = new Subject<any>();
  filteredSuggestions: any[] = [];
  pickedOption: FieldOption;

  constructor() {
    if (localStorage.getItem('lang') != null) {
      this.lang = localStorage.getItem('lang');
    }
  }

  search($event: any) {
    let aux: any[] = [];
    this.fieldInfo.options
      .filter((option) =>
        (this.lang === 'fr' ? option.frenchOptionName : option.optionName)
          .toLowerCase()
          .includes($event.query.toLowerCase()),
      )
      .map((optName) => aux.push(optName));
    this.filteredSuggestions = [...aux];
  }

  sendData(event) {
    if (event !== null) {
      //push the id of the picked option
      if (this.returnedValue.values.length > 0) {
        this.returnedValue.values[0].value = event.id.toString();
      } else {
        this.returnedValue.values.push({
          value: event.id.toString(),
        } as SingularValue);
      }
    } else {
      //user unpicked an option or tried to type a non-existing one
      this.returnedValue.values.pop();
    }

    this.customFieldOutput.next(this.returnedValue);
  }

  searchOptionById() {
    if (this.fieldValue.values.length < 1) return null;

    const optId = Number(this.fieldValue.values[0].value);
    for (let option of this.fieldInfo.options) {
      if (optId === option.id) {
        return option;
      }
    }
    return null;
  }

  initValues() {
    this.pickedOption = this.searchOptionById();
    //this would be null in 3 cases:
    //1- the user did not pick an option before.
    //2- the user deleted the picked option from the FormBuilder (value exists but does not match any existing option).
    //3- the user unpick an option.
    if (this.pickedOption !== null) {
      this.returnedValue.values = this.fieldValue.values;
    }
  }
}
