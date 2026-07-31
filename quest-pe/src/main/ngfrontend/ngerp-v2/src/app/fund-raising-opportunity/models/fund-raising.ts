import { FundRaisingOpportunity } from './fund-raising-opportunity';

export class FundRaising {
  id: number;
  fund: string;
  investorName: string;
  temperature: any;
  fundRaisingStatus: any;
  amount: number;
  high: number;
  low: number;
  leads: string;
  actions: any[];
  approach: Text;
  leadContacts: any[];
  fundName: any;
  investor: any;
  investorVehicle: any;
  source: any[];
  placementAgent: any[];
  fundRaisingName: string;
  Fund: string;
  Investor: string;
  FundRaisingStatus: string;
  Source: string;
  permissionLevel: number;

  constructor() {
    this.actions = [];
    this.source = [];
    this.leadContacts = [];
    this.placementAgent = [];
    this.leads = '';
    this.Source = '';
  }

  public convertToFR(data: any) {
    this.id = data.id;
    this.fund = data.fundName != null ? data.fundName.name : null;
    this.investorName = data.investor != null ? data.investor.shortName : null;
    this.temperature = data.temperature;
    this.fundRaisingStatus = data.fundRaisingStatus;
    this.amount = data.amount != null ? data.amount : 0;
    this.high = data.high != null ? data.high : 0;
    this.low = data.low != null ? data.low : 0;
    this.actions = data.actions;
    this.approach = data.approach;
    this.leadContacts = data.leadContacts;
    this.fundName = data.fundName;
    this.investor = data.investor;
    this.source = data.source;
    this.placementAgent = data.placementAgent;
    if (this.source.length != 0) {
      this.source.map((src) => {
        src.name = '';
        if (this.source.indexOf(src) == 0) {
          src.name += `${src.firstName} ${src.lastName}`;
        } else {
          src.name += `,${src.firstName} ${src.lastName}`;
        }
      });
    }
  }

  public convertFromFROpportunity(fundRaisingOpportunity: FundRaisingOpportunity) {
    this.id = fundRaisingOpportunity.id;
    this.fundName = fundRaisingOpportunity.fundName;
    this.investor = fundRaisingOpportunity.investor;
    this.investorVehicle = fundRaisingOpportunity.investorVehicle;
    this.fundRaisingStatus = fundRaisingOpportunity.fundRaisingStatus;
    this.temperature = fundRaisingOpportunity.temperature;
    this.source = fundRaisingOpportunity.source;
    this.leadContacts = fundRaisingOpportunity.leadContacts;
    this.amount = fundRaisingOpportunity.amount;
    this.high = fundRaisingOpportunity.high;
    this.low = fundRaisingOpportunity.low;
    this.approach = fundRaisingOpportunity.approach;
    this.placementAgent = fundRaisingOpportunity.placementAgent;
  }

  convertToExportData(data: any) {
    this.Fund = data.fundName != null ? data.fundName.name : null;
    this.Investor = data.investor != null ? data.investor.shortName : null;
    this.FundRaisingStatus = data.fundRaisingStatus != null ? data.fundRaisingStatus.value : '';
    if (data.source.length != 0) {
      data.source.map((src) => {
        if (data.source.indexOf(src) == 0) {
          this.Source += src.name;
        } else {
          this.Source += `,${src.name}`;
        }
      });
    }
  }
}
