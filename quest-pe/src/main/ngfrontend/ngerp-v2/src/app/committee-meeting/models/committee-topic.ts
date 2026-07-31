import { ActionFollowUp } from './action-follow-up';
import { CompanyDto } from 'src/app/company/models/companyDto';
import { ConditionFollowUp } from './condition-follow-up';

export class CommitteeTopic {
  id: number;
  topic?: string;

  deal?: any;
  description: string;
  actionsFollowUp: ActionFollowUp[] = [];

  conditionsFollowUp: ConditionFollowUp[] = [];
  relatedTo: CompanyDto;

  constructor() {
    this.actionsFollowUp = [];
    this.conditionsFollowUp = [];
  }
}
