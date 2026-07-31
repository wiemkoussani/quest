import { Injectable } from '@angular/core';
import { FormGroup } from '@angular/forms';

export interface formControlElement {
  [key: string]: string;
}

@Injectable({
  providedIn: 'root',
})
export class ClickableColumnsFormPickerService {
  /**
   * consider that we have some initial elements
   * we need a form value to make our search in the initial element
   * we pick the value from the initial element and patch the form group
   * in many cases the for will be updated automatically
   *
   * example :
   *   filterForm = this.fb.group({
   *         categories: [[]], locations: [[]], status: [[]],
   *         ruleId: -1
   *     });
   *
   * when we want to patch the categories we choose  categories formKey
   * Nb :
   * the filter works only when the initial elements have the type formControlElement
   *
   * @param initialElements
   * @param formValue
   * @param formKey
   * @param keyOfSearchIn
   * @param filterForm
   */
  public patchFormList<k extends formControlElement, T extends keyof formControlElement>(
    initialElements: k[],
    formValue: string,
    formKey: string,
    keyOfSearchIn: T,
    filterForm: FormGroup,
  ) {
    let elementToPatch = initialElements.filter(
      (element) =>
        element[keyOfSearchIn].toUpperCase() === formValue.toUpperCase() ||
        element[keyOfSearchIn].replace('_', ' ').toUpperCase() === formValue.toUpperCase(),
    );

    if (elementToPatch.length <= 0) {
      throw Error('form could not be patched, element not found ');
    }

    let patch = elementToPatch[0];

    filterForm.patchValue({ [formKey]: [patch] });
    return patch;
  }
}
