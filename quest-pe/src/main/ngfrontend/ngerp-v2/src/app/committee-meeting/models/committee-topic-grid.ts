import { Parameter } from 'models-lib';

export class CommitteeTopicGrid {
  id: number;
  date: Date;
  topics: any[] = [];
  committeeType: Parameter;
  constructor() {}
}
