import { Loan } from 'src/app/loans/models/loan';
import { InvestorName } from '../../investors/models/investor-name';
import { InvestorCashflowType } from './investor-cashflow-type';
import { Currency } from 'models-lib';

export class CapitalCallAndDistParameters {
  investors: InvestorName[];
  cashflowTypes: InvestorCashflowType[];
  loans: Loan[];
  currencies: Currency[];

  constructor() {
    this.investors = [];
    this.cashflowTypes = [];
  }
}
