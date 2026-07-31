import { FundName, AfricInvestEntityDto } from 'models-lib';
import { InvestorCashflowType } from './investor-cashflow-type';
import { Loan } from 'src/app/loans/models/loan';
import { LoanPortion } from 'src/app/loans/models/loan-portion';

export class CapitalCallAndDistribution {
  id: number;
  amount: number;
  date: Date;
  description: Text;
  fund: FundName;
  investor: AfricInvestEntityDto;
  permissionLevel: number;
  typeCashflow: any;
  loan: Loan;
  selectedLoanPortion: LoanPortion;
  amountSecondary: number;
  currency: any;
  subFund: any;
  fundShareholding: any;

  constructor() {
    // this.amount = 0;
    this.amountSecondary = 0;
  }
}
