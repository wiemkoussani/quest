export class SnapshotFilter {
  funds: number[];
  officeInCharge: number[];
  dealTemperature: number[];
  fund: any[];
  investor: any[];
  combineDealsMode: number;
  synonymsMode: number;

  constructor() {
    this.funds = [];
    this.officeInCharge = [];
    this.dealTemperature = [];
    this.fund = [];
    this.investor = [];
    this.combineDealsMode = 1;
    this.synonymsMode = 1;
  }
}
