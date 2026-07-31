import { SubmittedForm } from '../custom-form/SubmittedForm';
export class KycContact {
  id: number;
  pep: boolean;
  pepDescription: string;
  haveReputationIssues: boolean;
  issuesDescription: string;
  fatcaStatusType: string;
  fatcaDescription: Text;
  documents: any[];
  contact: number;
  deletedDocs: number[];
  submittedForm: SubmittedForm;

  constructor() {
    this.documents = [];
    this.deletedDocs = [];
  }
}
