export class CashflowFilter {
  companies: any[];
  endDate: Date;
  fund: any[];
  startDate: Date;
  transactionNature: any[];
  lastValuation: boolean;

  constructor() {
    this.companies = [];
    this.fund = [];
    this.transactionNature = [];
    this.lastValuation = false;
  }
}
