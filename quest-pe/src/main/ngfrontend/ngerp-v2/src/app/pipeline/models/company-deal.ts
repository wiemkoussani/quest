export class CompanyDeal {
  confidential: boolean;
  country: any;
  investmentEntities: any;
  investmentType: string;
  office: any;
  sourceName: any;
  sourceType: any;
  totalDealSize: number;
  id: number;
  status: string;
  constructor() {
    this.investmentEntities = {};
    this.investmentEntities.firstInvestment = {};
    this.totalDealSize = 0;
  }
}
