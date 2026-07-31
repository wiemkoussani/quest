import { FundName, Parameter } from 'models-lib';

export class LoanParameters {
  funds: FundName[];
  spvs: any[];
  currencies: any[];
  receivableTypes: Parameter[];
  investementCashflowTypes: any[];
  constructor() {
    this.funds = [];
    this.spvs = [];
    this.currencies = [];
    this.receivableTypes = [];
    this.investementCashflowTypes = [];
  }
}
