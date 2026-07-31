export class Financial {
  capital: number = 0;
  cashAndCashEquivalent: number = 0;
  creationDate: any = null;
  currency: any = null;
  date: Date = null;
  debt: number = 0;
  dividendRevenue: number = 0;
  documents: any[];
  financialCost: number = 0;
  id: number;
  interestRevenue: number = 0;
  investmentInDebt: number = 0;
  investmentInEquity: number = 0;
  netIncome: number = 0;
  otherLiabilities: number = 0;
  professionalFees: number = 0;
  realizedUnrealizedCapitalGain: number = 0;
  receivables: number = 0;
  reserves: number = 0;
  spv: any = null;
  totalAsset: number = 0;
  totalShareholdersFunds: number = 0;
  totalShareholdersFundsAndLiabilities: number = 0;

  constructor() {
    this.documents = [];
  }
}
