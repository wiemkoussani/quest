import { CustomFieldValue } from './CustomFIeldValue';

export class SubmittedForm {
  id: number;
  customFieldValues: CustomFieldValue[];

  constructor() {
    this.customFieldValues = [];
  }
}
