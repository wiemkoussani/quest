import { SubmittedForm } from './SubmittedForm';
import { CustomField } from './CustomField';
import { SingularValue } from './SingularValue';

export class CustomFieldValue {
  id: CustomFieldValueCompositeKey;
  customField: CustomField;
  submittedForm: SubmittedForm;
  value: string; //Deprecated
  extraValues: string[] = []; //Deprecated
  fieldValues: string[] = []; //Deprecated

  values: SingularValue[] = [];

  constructor(id: CustomFieldValueCompositeKey, values: SingularValue[]) {
    this.id = id;
    this.values = values;
  }
}

export class CustomFieldValueCompositeKey {
  customFieldId: number;
  submittedFormId: number;
  constructor(customFieldId: number, submittedFormId: number) {
    this.customFieldId = customFieldId;
    this.submittedFormId = submittedFormId;
  }
}
