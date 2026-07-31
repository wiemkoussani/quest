import { Parameter } from 'models-lib';
import { InvestorCashflowType } from 'src/app/capital-calls-distributions/models/investor-cashflow-type';
import { InvestmentCashflowType } from 'src/app/parameters/models/investment-cashflow-type';
import { LoanCategoryEnum } from './LoanCategoryEnum';

export class LoanConfiguration {
  id: number;
  receivableDefaultType: Parameter;
  payableDefaultType: Parameter;
  investementCashflowType: InvestmentCashflowType;
  investorCashflowType: InvestorCashflowType;
  valuationCashflowType: InvestmentCashflowType;
  loanCategory: any;

  constructor() {}
}
