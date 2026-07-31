export class CompanyDeal {
  id: number;
  company: string;
  status: string;
  substatus: string;
  fund: string;
  dealSize: number;
  currency: string;
  probability: number;
  office: string;
  region: string;
  dealSource: string;
  startDate: Date;

  constructor() {}

  convertToDeal(data: any) {
    this.id = data.id;
    this.company = data.companyShortName;
    this.status = data.dealStatus;
    if (data.subStatus != null) {
      this.substatus = data.subStatus.value;
    }
    if (data.investmentEntities.firstInvestment != null) {
      this.fund = data.investmentEntities.firstInvestment.investmentEntity.name;
      if (data.investmentEntities.secondInvestment != null) {
        this.fund += `, ${data.investmentEntities.secondInvestment.investmentEntity.name}`;
      }
      this.dealSize = data.investmentEntities.firstInvestment.investmentSize;
    }
    if (data.currency != null) {
      this.currency = data.currency.name;
    }
    if (data.office != null) {
      this.office = data.office.officeName;
    }
    if (data.country != null) {
      this.region = data.country.name;
    }
    this.dealSource = data.sourceName;
    this.startDate = data.identifiedDate;
  }
}
