import { CompanyDto } from '../../company/models/companyDto';
import { AIUserDto } from 'models-lib';
import { CommitteeTopic } from './committee-topic';
import { ActionFollowUp } from './action-follow-up';
import { ConditionFollowUp } from './condition-follow-up';

export class FollowUp {
  id: number;
  topic: string;
  discussion: string;
  action: string;
  relatedTo: CompanyDto;
  initialDate: Date;
  updatedDate: Date;
  comment: string;
  owner: AIUserDto;
  attachement: any[];
  status: string;
  statusObj: any;
  attachementsDisplay: string;
  owners: any[];
  reminderBefore: number;
  committeeTopic: CommitteeTopic = new CommitteeTopic();
  actionsFollowUp: ActionFollowUp[] = [];
  committeeDecision: any;
  mainReasons: any[];
  detailedReason: string;
  committeeId: number;
  committeeType: any;
  date: Date;
  permissionLevel: number;

  constructor() {
    this.attachement = [];
  }
}
