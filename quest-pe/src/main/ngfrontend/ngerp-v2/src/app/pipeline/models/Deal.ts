export class Deal {
  companyShortName: string;
  companyStatus: string;
  confidential: boolean;
  country: any;
  currency: any;
  dealStatus: string;
  hotDeal: any;
  id: number;
  identifiedDate: number;
  investmentEntities: any;
  investmentType: string;
  office: any;
  //relatedInvestments: any[] = [];
  sectors: any[] = [];
  sourceName: string;
  sourceType: any;
  subStatus: any;

  sectorsDisplayName: string = '';
  fundsDisplayName: string = '';

  convertToDeal(entity) {
    this.companyShortName = entity.companyShortName;
    this.companyStatus = entity.companyStatus;
    this.confidential = entity.confidential;
    this.country = entity.country ? entity.country : '-';
    this.currency = entity.currency ? entity.currency.name : '-';
    this.dealStatus = entity.dealStatus;
    this.hotDeal = entity.hotDeal ? entity.hotDeal.value : '-';
    this.id = entity.id;
    this.identifiedDate = entity.identifiedDate;
    this.investmentEntities = entity.investmentEntities;
    this.investmentType = entity.investmentType;
    this.office = entity.office;
    // this.relatedInvestments = entity.relatedInvestments;
    this.sectors = entity.sectors;
    this.sourceName = entity.sourceName;
    this.sourceType = entity.sourceType;
    this.subStatus = entity.subStatus ? entity.subStatus.value : '-';

    if (this.sectors.length !== 0) {
      this.sectors.map((sector) => {
        let sectorName = `${sector.name}.` + `\n`;
        this.sectorsDisplayName += sectorName;
      });
    } else {
      this.sectorsDisplayName = '-';
    }
  }
}
