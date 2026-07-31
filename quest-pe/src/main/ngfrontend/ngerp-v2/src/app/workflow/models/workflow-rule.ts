import { Company } from '../../profile/models/company';
import { CustomWorkflow } from 'models-lib';

export class WorkflowRule {
  id: number;
  name: string;
  companyProfiles: Company[];
  rank: any;
  workflow: CustomWorkflow;

  constructor() {
    this.companyProfiles = [];
    this.rank = null;
    this.workflow = null;
  }
}
