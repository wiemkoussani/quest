import { isUndefined } from 'lodash';

export class TeamMember {
  id: number;
  label: string;
  type: string;
  boardMember: boolean;
  investmentTeamMember: boolean;
  positions: any[];
  constructor();
  constructor(id?: any, label?: any, type?: any, boardMember?: any, investmentTeamMember?: any) {
    isUndefined(id) ? (this.id = null) : (this.id = id);
    isUndefined(label) ? (this.label = '') : (this.label = label);
    isUndefined(type) ? (this.type = 'Simple') : (this.type = type);
    isUndefined(boardMember) ? (this.boardMember = false) : (this.boardMember = boardMember);
    isUndefined(investmentTeamMember)
      ? (this.investmentTeamMember = false)
      : (this.investmentTeamMember = investmentTeamMember);
  }
}
