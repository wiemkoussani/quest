import { TeamGroup } from 'models-lib';

export class ProcessFieldsFormParameters {
  teamGroups: TeamGroup[];
  constructor() {
    this.teamGroups = [];
  }
}
