import { Parameter } from 'models-lib';

export class MeetingCategory {
  id: number;
  label: string;
  active: boolean;
  meetingTypes: Parameter[];
  identified: boolean;
  inPortfolio: boolean;
  exited: boolean;
  dead: boolean;
  sortRank: number;

  constructor() {
    this.meetingTypes = [];
  }
}
