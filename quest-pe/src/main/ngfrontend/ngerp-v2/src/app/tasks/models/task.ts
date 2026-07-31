import { AIUserDto } from 'models-lib';
import { SpecificTaskTypeEnum } from './specific-task-type.enum';

export class Task {
  id: number;
  subject: string;
  creationDate: Date;
  createdBy: AIUserDto;
  deadlineDate: Date;
  date: Date;
  archived: boolean;
  type: SpecificTaskTypeEnum;
  relatedTo: { name: string; type: 'DEAL' | 'COMPANY' | 'FUND' | any }[];

  constructor() {}
}
