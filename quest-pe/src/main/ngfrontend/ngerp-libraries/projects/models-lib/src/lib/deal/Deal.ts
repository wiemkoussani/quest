import { Office } from '../team/office';

export class Deal {
  public static fundNotSpecified = { id: -1, name: 'DETAIL.FUND_NOT_SPECIFIED' };

  companyShortName: string;
  companyId:number;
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
  office: Office;
  //relatedInvestments: any[] = [];
  sectors: any[] = [];
  sectorNames: string[] = [];
  sourceName: string;
  sourceType: any;
  subStatus: any;
  africinvestSector = '';
  sectorsDisplayName: string = '-';
  fundsDisplayName: string = Deal.fundNotSpecified.name;
  backgroundColor: string;
  soughtTransaction: string = '';
  businessDescription: string = '';
  companyDescription: string = '';
  invList: any = [];
  permissionLevel;

  constructor() {}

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
    //this.relatedInvestments = entity.relatedInvestments;
    this.sectors = entity.sectors;
    this.sourceName = entity.sourceName;
    this.sourceType = entity.sourceType;
    this.subStatus = entity.subStatus ? entity.subStatus.value : '-';
    this.businessDescription = entity.businessDescription;
    this.companyDescription = entity.companyDescription;
    this.soughtTransaction = entity.soughtTransaction;
    this.africinvestSector = entity.africinvestSector;
    this.backgroundColor = entity.dealStatusColor;
    if (this.sectors.length > 0) {
      this.sectors.map((sector) => {
        this.sectorNames.push(sector.name);
        let sectorName = `${sector.name}.` + `\n`;
        this.sectorsDisplayName += sectorName;
      });
    }
    let investmentEntity = this.investmentEntities;
    if (this.isFirstInvestmentExist(investmentEntity)) {
      this.invList.push({
        name: investmentEntity.firstInvestment.investmentEntity.name,
        id: investmentEntity.firstInvestment.investmentEntity.id,
      });
    }
    investmentEntity.coInvestments.forEach((investment) => {
      if (investment.investmentEntity != null) {
        this.invList.push({
          name: investment.investmentEntity.name,
          id: investment.investmentEntity.id,
        });
      }
    });
    if (this.invList.length == 0) {
      this.invList.push(Deal.fundNotSpecified);
    }
    this.permissionLevel = entity.permissionLevel;
    this.companyId =entity.companyId;
  }

  static convertToDeal(entity): Deal {
    let deal: Deal = new Deal();
    deal.companyShortName = entity.companyShortName;
    deal.companyStatus = entity.companyStatus;
    deal.confidential = entity.confidential;
    deal.country = entity.country ? entity.country : '-';
    deal.currency = entity.currency ? entity.currency.name : '-';
    deal.dealStatus = entity.dealStatus;
    deal.hotDeal = entity.hotDeal ? entity.hotDeal.value : '-';
    deal.id = entity.id;
    deal.identifiedDate = entity.identifiedDate;
    deal.investmentEntities = entity.investmentEntities;
    deal.investmentType = entity.investmentType;
    deal.office = entity.office;
    //deal.relatedInvestments = entity.relatedInvestments;
    deal.sectors = entity.sectors;
    deal.sourceName = entity.sourceName;
    deal.sourceType = entity.sourceType;
    deal.subStatus = entity.subStatus ? entity.subStatus.value : '-';
    deal.businessDescription = entity.businessDescription;
    deal.companyDescription = entity.companyDescription;
    deal.soughtTransaction = entity.soughtTransaction;
    deal.africinvestSector = entity.africinvestSector;
    deal.backgroundColor = entity.dealStatusColor;
    if (deal.sectors.length !== 0) {
      deal.sectors.map((sector) => {
        deal.sectorNames.push(sector.name);
        let sectorName = `${sector.name}.` + `\n`;
        deal.sectorsDisplayName += sectorName;
      });
    }

    if (
      deal.investmentEntities.firstInvestment?.investmentEntity?.name ||
      deal.investmentEntities.secondInvestment?.investmentEntity?.name
    ) {
      let firstInvestment = deal.investmentEntities.firstInvestment?.investmentEntity?.name
        ? deal.investmentEntities.firstInvestment?.investmentEntity?.name
        : '';
      let secondInvestment = deal.investmentEntities.secondInvestment?.investmentEntity?.name
        ? deal.investmentEntities.secondInvestment?.investmentEntity?.name
        : '';
      deal.fundsDisplayName = `${firstInvestment} . ${secondInvestment}`;
    }
    deal.permissionLevel = entity.permissionLevel;

    return deal;
  }

  private isFirstInvestmentExist(investmentEntity: any) {
    return (
      investmentEntity &&
      investmentEntity.firstInvestment &&
      investmentEntity.firstInvestment.investmentEntity &&
      investmentEntity.firstInvestment.investmentEntity.name
    );
  }

  private isSecondInvestmentExist(investmentEntity: any) {
    return (
      investmentEntity &&
      investmentEntity.secondInvestment &&
      investmentEntity.secondInvestment.investmentEntity &&
      investmentEntity.secondInvestment.investmentEntity.name
    );
  }
}
