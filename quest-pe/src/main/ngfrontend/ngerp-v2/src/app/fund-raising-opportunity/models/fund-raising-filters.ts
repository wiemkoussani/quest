export class FundRaisingFilters {
  fund: any[];
  fundRaisingStatus: any[];
  investor: any[];
  investorVehicle: any[];
  temperature: any[];
  readonly: boolean;
  entityId: any;
  revisionNumber: any;

  constructor() {
    this.fund = [];
    this.fundRaisingStatus = [];
    this.investor = [];
    this.investorVehicle = [];
    this.temperature = [];
  }
}
