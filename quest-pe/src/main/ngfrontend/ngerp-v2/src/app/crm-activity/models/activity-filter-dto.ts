import { Parameter } from 'models-lib';

export class ActivityFilterDto {
  type: Parameter[] = [];

  endDate: Date;

  startDate: Date;

  relatedTo: any[] = [];

  constructor() {}
}
