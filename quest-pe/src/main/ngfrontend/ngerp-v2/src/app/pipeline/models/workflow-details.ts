import { AIUser } from 'models-lib';

export class WorkflowDetails {
  applicant: AIUser;
  currentStatus: string;
  requestedStatus: string;
  date: Date;
  validationRequest: any[];
  onHold: boolean;
  dead: boolean;

  constructor() {
    this.validationRequest = [];
  }
}
