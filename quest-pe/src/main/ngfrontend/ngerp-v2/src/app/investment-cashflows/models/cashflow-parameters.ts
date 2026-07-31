import { Loan } from 'src/app/loans/models/loan';

export class CashflowParameters {
  investmentCashflowTypes: any[];
  exitTypes: any[];
  valuationMethods: any[];
  currencies: any[];
  loans: Loan[];
  cashflowStages: any[];
  options: any[];
  constructor() {
    this.investmentCashflowTypes = [];
    this.exitTypes = [];
    this.valuationMethods = [];
    this.currencies = [];
    this.loans = [];
    this.cashflowStages = [];
    this.options = [];
  }
}
