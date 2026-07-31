export class CashflowFilter {
  companies: any[];
  endDate: Date;
  funds: any[];
  startDate: Date;
  transactionNature: any[];

  constructor() {
    this.companies = [];
    this.funds = [];
    this.transactionNature = [];
  }
}
