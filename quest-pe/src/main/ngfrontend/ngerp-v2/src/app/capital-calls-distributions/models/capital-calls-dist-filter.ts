import { FundName, Investor } from 'models-lib';
import { InvestorCashflowType } from './investor-cashflow-type';
import { isNil } from 'lodash';

export class CapitalCallsFilter {
  endDate: Date;
  funds: FundName[];
  investors: Investor[];
  startDate: Date;
  typeCashflow: InvestorCashflowType[];
  lastResidualValue: Boolean;

  constructor(fund?: FundName) {
    this.funds = [];
    this.investors = [];
    this.typeCashflow = [];
    this.lastResidualValue = false;
    if (!isNil(fund)) this.funds.push(fund);
  }
}
