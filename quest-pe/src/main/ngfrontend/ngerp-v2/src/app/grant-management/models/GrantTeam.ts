import { AIUser } from 'models-lib';

export class GrantTeam {
  id: number;
  investmentSupportManager: AIUser[] = [];
  financialDirector: AIUser[] = [];
  generalDirector: AIUser;
  grantId: number;

  constructor() {
    this.investmentSupportManager = [];
    this.financialDirector = [];
    this.generalDirector = null;
  }
}
