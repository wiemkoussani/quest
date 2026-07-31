import { AIUserDto } from 'models-lib';
import { FollowUp } from './follow-up';

export class ActionFollowUp {
  id: number;
  action: string = '';
  initialDate: Date;
  updatedDate: Date;
  comment: string;
  owner: AIUserDto;
  status: string;
  statusObj: any;
  owners: any[] = [];
  reminderBefore: number;
  //committeeFollowUp: FollowUp;
  constructor() {
    this.owners = [];
  }
}
