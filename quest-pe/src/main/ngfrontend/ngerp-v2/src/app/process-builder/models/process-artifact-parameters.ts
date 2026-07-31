import { TeamGroup } from 'models-lib';

export class ProcessArtifactParameters {
  teamGroups: TeamGroup[];
  constructor() {
    this.teamGroups = [];
  }
}
