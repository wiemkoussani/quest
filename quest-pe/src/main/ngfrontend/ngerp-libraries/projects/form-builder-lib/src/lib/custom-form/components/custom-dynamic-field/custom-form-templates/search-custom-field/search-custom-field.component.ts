import { Component, Inject, Input } from '@angular/core';
import { AfricinvestEntity, CustomField, CustomFieldValue, SingularValue } from 'models-lib';
import { Subject } from 'rxjs';
import { SearchServiceInterface } from '../../../../interfaces/search-service-interface';

@Component({
  selector: 'app-search-custom-field',
  templateUrl: './search-custom-field.component.html',
  styleUrls: ['./search-custom-field.component.css'],
})
export class SearchCustomFieldComponent {
  @Input() fieldInfo: CustomField;
  @Input() submitted: boolean;
  @Input() isDisabled: boolean = false;
  @Input() returnedValue: CustomFieldValue;
  @Input() isMandatoryOverview: boolean;

  @Input()
  set fieldValue(value: CustomFieldValue) {
    if (value) {
      this._fieldValue = value;
      this.searchSelectedOptions();
    }
  }

  get fieldValue(): CustomFieldValue {
    return this._fieldValue;
  }

  _fieldValue: CustomFieldValue;
  customFieldOutput = new Subject<any>();
  selectedOptions: AfricinvestEntity[] = [];

  constructor(@Inject('SearchService') public searchService: SearchServiceInterface) {}

  searchSelectedOptions() {
    const selectedIds: number[] = this.fieldValue.values.map((val) => Number(val.value));

    this.searchService.getEntitiesByIds(selectedIds).subscribe((res: AfricinvestEntity[]) => {
      this.selectedOptions = res;
    });
  }

  sendData(event) {
    if (event !== null) {
      this.selectedOptions = event;
      this.returnedValue.values = this.selectedOptions.map((opt) => ({ value: opt.id.toString() } as SingularValue));
      this.customFieldOutput.next(this.returnedValue);
    }
  }
}
