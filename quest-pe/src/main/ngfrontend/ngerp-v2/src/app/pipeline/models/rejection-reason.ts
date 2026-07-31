import { TeamManagement } from 'models-lib';

export class RejectionReason {
  reasonOfRejection: string;
  teams: TeamManagement[];
  constructor() {
    this.reasonOfRejection = '';
    this.teams = [];
  }
}
