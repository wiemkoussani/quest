import { AIUser } from 'models-lib';
import { SpecificTaskTypeEnum } from './specific-task-type.enum';

export class DelegationTask {
  id: number;
  sender: AIUser;
  delegate: AIUser;
  creationDate: Date;
  tasktype: string;
  taskId: number;
  description: string;
  validationType: any;
  processType: any;
  specificType: SpecificTaskTypeEnum;

  constructor() {}
}
