import { Shareholder2 } from './shareholder2';
import { ShareholdingRecord } from './shareholding-record';
import { AfricInvestEntityDto } from 'models-lib';
export interface ShareholdingHeader {
  id: number;
  transferFrom: AfricInvestEntityDto;
  transferTo: AfricInvestEntityDto;
  transferAmount: number;
  splitCoefficient: number;
  conversionPrice: number;
  sharesIssued: number;
  shareholdingSimpleParameters: ShareholdingSimpleParameter[];
  shareholdingCapitalIncreaseParameters: ShareholdingCapitalIncreaseParameter[];
}
export interface ShareholdingSimpleParameter {
  id: number;
  shareholderDetails: AfricInvestEntityDto;
  amount: number;
}
export interface ShareholdingCapitalIncreaseParameter {
  id: number;
  shareholderDetails: AfricInvestEntityDto;
  numberOfShares: number;
  amount: number;
}
export class ShareholdingEvent {
  id: number;
  date: Date;
  eventType:
    | 'ENTRY'
    | 'PRIOR_ENTRY'
    | 'TRANSFER'
    | 'STOCK'
    | 'SPLIT'
    | 'CASHOUT'
    | 'CONVERSION'
    | 'INCREASE'
    | 'INCORPORATION';
  from: Shareholder2;
  to: Shareholder2;
  header: ShareholdingHeader;
  amount: number;
  shareholdingRecords: ShareholdingRecord[];
  totalShares: number;
  totalSharesPercentage: number;
  label: string;
  newShareIssued: number;
  preTotalShares: number;
  preSharePrice: number;
  preInvestmentValuation: number;
  postTotalShares: number;
  postSharePrice: number;
  postInvestmentValuation: number;
  capitalStock: number;
  constructor() {
    this.id = null;
    this.date = null;
    this.eventType = null;
    this.from = null;
    this.to = null;
    this.amount = null;
    this.shareholdingRecords = [];
    this.totalShares = null;
    this.totalSharesPercentage = null;
    this.label = null;
    this.newShareIssued = null;
    this.preTotalShares = null;
    this.preSharePrice = null;
    this.preInvestmentValuation = null;
    this.postTotalShares = null;
    this.postSharePrice = null;
    this.postInvestmentValuation = null;
    this.capitalStock = null;
  }
}
