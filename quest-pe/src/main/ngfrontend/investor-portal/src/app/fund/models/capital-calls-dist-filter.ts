export class CapitalCallsFilter {
  endDate: Date;
  funds: any[];
  investors: any[];
  startDate: Date;
  typeCashflow: any[];
  lastResidualValue: boolean;

  constructor() {
    this.funds = [];
    this.investors = [];
    this.typeCashflow = [];
    this.lastResidualValue = false;
  }
}
