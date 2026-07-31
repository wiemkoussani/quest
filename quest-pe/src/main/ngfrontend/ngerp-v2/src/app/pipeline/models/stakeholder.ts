import { AfricInvestEntityDto, SubmittedForm } from 'models-lib';

export class Stakeholder {
  id: number;
  stakeholderInfo: AfricInvestEntityDto;
  role: any;
  dealId: number;
  submittedForm: SubmittedForm;
}
