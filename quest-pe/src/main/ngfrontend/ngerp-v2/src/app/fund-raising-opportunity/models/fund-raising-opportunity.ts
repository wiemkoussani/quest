export class FundRaisingOpportunity {
  id: number;
  fundName: any;
  investor: any;
  investorVehicle: any;
  fundRaisingStatus: any;
  temperature: any;
  investorStatus: any;
  source: any[];
  leadContacts: any[];
  amount: number;
  high: number;
  low: number;
  nextActionDate: Date;
  approach: Text;
  placementAgent: any[];

  constructor() {
    this.source = [];
    this.leadContacts = [];
    this.placementAgent = [];
    this.amount = 0;
    this.high = 0;
    this.low = 0;
  }
}
