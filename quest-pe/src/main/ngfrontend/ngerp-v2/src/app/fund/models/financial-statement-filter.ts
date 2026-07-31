import { FundName } from 'models-lib';

export class FinancialStatementFilter {
  funds: FundName[];

  constructor() {
    this.funds = [];
  }
}
