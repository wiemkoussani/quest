export class CapitalCallsFilter {
  endDate: Date;
  funds: any[];
  investors: any[];
  startDate: Date;
  typeCashflow: any[];

  constructor() {
    this.funds = [];
    this.investors = [];
    this.typeCashflow = [];
  }
}
