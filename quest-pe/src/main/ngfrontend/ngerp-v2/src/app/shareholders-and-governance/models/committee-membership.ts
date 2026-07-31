import { SubmittedForm } from 'models-lib';
import { CommitteeMember } from 'src/app/pipeline/models/committee-member';

export class CommitteeMembership {
  endDate: Date;
  id: number;
  independant: boolean;
  name: any;
  representing: any;
  startDate: Date;
  himself: any;
  type: any;
  committeeMember: CommitteeMember;
  submittedForm: SubmittedForm;

  constructor() {}
}
