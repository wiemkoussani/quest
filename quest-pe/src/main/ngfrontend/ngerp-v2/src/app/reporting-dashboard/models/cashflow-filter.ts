export class CashflowFilter {
  id: number;
  funds: number[];
  investors: number[];
  companies: number[];
  cashflowStartDate: Date;
  cashflowEndDate: Date;

  constructor() {
    this.funds = [];
    this.investors = [];
    this.companies = [];
  }
}
