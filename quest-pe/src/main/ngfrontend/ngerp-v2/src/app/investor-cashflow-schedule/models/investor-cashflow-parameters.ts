import { FundName } from 'models-lib';
import { InvestorName } from 'src/app/investors/models/investor-name';

export class InvestorCashflowParameters {
  investors: InvestorName[];
  funds: FundName[];

  constructor() {
    this.investors = [];
    this.funds = [];
  }
}
