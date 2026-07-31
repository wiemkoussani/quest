import { Injectable } from '@angular/core';
import { FormGroup } from '@angular/forms';
import { formControlProperty } from '../../models/table/form-control-property';

@Injectable({
  providedIn: 'root',
})
export class FilterCalculatorService {
  /**
   * do the calculation when
   * clicking on filter button
   * resetting filter button
   * anything related to filter like filtering wih saved search click
   * the filter state popup that appear when hovering on filter button
   * change depending on the state of the form control then it depends on formControlProperties
   * setting isPresent to false
   * @param filterForm the formGroup that is related to a specific filter
   * @param formControlProperties save properties about the form control
   */
  getTotalAndUpdateFormControlPropertiesState(filterForm: FormGroup, formControlProperties: formControlProperty[]) {
    let total = 0;
    formControlProperties.map((formControlProperty: formControlProperty) => {
      if (this.isFormGroupWithFormControlNameArray(filterForm, formControlProperty.name)) {
        if (this.isFormGroupWithFormControlNameNotEmptyArray(filterForm, formControlProperty.name)) {
          total++;
          formControlProperty.isPresent = true;
          let isSimpleArray = formControlProperty['field'] === null;
          if (isSimpleArray) {
            formControlProperty.content = [...filterForm.get(formControlProperty.name).value];
          } else {
            formControlProperty.content = [
              this.getValueFromFormGroupWithFormControlNameEqual(
                filterForm,
                formControlProperty.name,
                formControlProperty,
              ),
            ];
          }
        } else {
          formControlProperty.isPresent = false;
        }
      } else if (this.isNotEmptyStringOfFormControl(filterForm, formControlProperty.name)) {
        total++;
        formControlProperty.isPresent = true;
        formControlProperty.content = [filterForm.get(formControlProperty.name).value];
      } else if (this.isNotEmptyDateOfFormControl(filterForm, formControlProperty.name)) {
        total++;
        formControlProperty.isPresent = true;
        formControlProperty.content = [new Date(filterForm.get(formControlProperty.name).value)];
      } else if (this.isFormControlContainBoolean(filterForm, formControlProperty.name)) {
        total++;
        formControlProperty.isPresent = true;
        formControlProperty.content = ['Enabled'];
      } else if (
        filterForm.get(formControlProperty.name).value != null &&
        Object.keys(filterForm.get(formControlProperty.name).value).length !== 0
      ) {
        total++;
        formControlProperty.isPresent = true;
        formControlProperty.content = [filterForm.get(formControlProperty.name).value[formControlProperty['field']]];
      } else {
        formControlProperty.isPresent = false;
      }
    });
    return total;
  }
  private isFormControlContainBoolean(formGroup: FormGroup, name: string) {
    return typeof formGroup.get(name).value == 'boolean' && formGroup.get(name).value === true;
  }

  private isNotEmptyStringOfFormControl(formGroup: FormGroup, name: string) {
    return typeof formGroup.get(name).value == 'string' && formGroup.get(name).value != '';
  }
  private isNotEmptyDateOfFormControl(formGroup: FormGroup, name: string) {
    return formGroup.get(name).value instanceof Date;
  }

  private getValueFromFormGroupWithFormControlNameEqual(
    formGroup: FormGroup,
    name: string,
    formControlProperty: formControlProperty,
  ) {
    return formGroup.get(name).value?.map((formControlValue) => formControlValue[formControlProperty['field']]);
  }

  private isFormGroupWithFormControlNameArray(formGroup: FormGroup, formControlPropertyName: string) {
    console.log(formGroup.get(formControlPropertyName));
    console.log(Array.isArray(formGroup.get(formControlPropertyName).value));

    return Array.isArray(formGroup.get(formControlPropertyName).value);
  }

  private isFormGroupWithFormControlNameNotEmptyArray(formGroup: FormGroup, formControlPropertyName: string) {
    return formGroup.get(formControlPropertyName).value.length !== 0;
  }
}
