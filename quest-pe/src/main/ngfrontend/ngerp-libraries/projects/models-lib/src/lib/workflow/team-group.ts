import { TeamMember } from './team-member';

export class TeamGroup {
  id: number;
  label: string;
  teamMemberList: TeamMember[];

  constructor() {
    this.id = null;
    this.label = '';
    this.teamMemberList = [];
  }
}
