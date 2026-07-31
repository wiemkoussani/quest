export class CashflowFilter {
  companies: any[];
  endDate: Date;
  fund: any[];
  subFund: any[];
  startDate: Date;
  transactionNature: any[];
  lastValuation: Boolean;
  valuationOnly: boolean;
  includeValuation: boolean;
  instruments: any[];
  instrumentType: any[];
  investmentScope: any[];

  constructor(lastValuation?: boolean) {
    this.companies = [];
    this.fund = [];
    this.subFund = [];
    this.transactionNature = [];
    this.lastValuation = false;
    this.valuationOnly = false;
    this.includeValuation = false;
    this.instruments = [];
    this.instrumentType = [];
    this.investmentScope = [];

  }
}
