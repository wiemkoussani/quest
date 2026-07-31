import { FundName } from 'models-lib';
import { InvestorName } from 'src/app/investors/models/investor-name';

export class InvestorCashflowFilter {
  fund: FundName;
  investor: InvestorName;
  fromDate: Date;
  toDate: Date;
}
