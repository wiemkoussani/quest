import { AIUserDto } from 'models-lib';

export class ConditionFollowUp {
  id: number;
  condition: string = '';
  comment: string;
  owner: AIUserDto;
  status: any;
  statusObj: any;
  owners: any[] = [];
  //committeeFollowUp: FollowUp;
  constructor() {
    this.owners = [];
  }
}
