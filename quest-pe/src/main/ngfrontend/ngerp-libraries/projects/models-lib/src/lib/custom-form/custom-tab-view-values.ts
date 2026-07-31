import { SubmittedForm } from './SubmittedForm';

export class CustomTabViewValues {
  id: number;
  entityId: number;
  submittedForm: SubmittedForm;
  constructor(id: number, entityId: number, submittedForm: SubmittedForm) {
    this.id = id;
    this.entityId = entityId;
    this.submittedForm = submittedForm;
  }
}
