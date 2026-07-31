import { isNil } from 'lodash';

export class PortfolioOverview {
  id: number;
  name: string;
  shortName: string;
  parentGroup: string;
  country: string;
  countriesOfOperation: string = '';
  sector: string = '';
  status: string;
  website: string;
  auditor: string;
  operationType: string;
  sourceType: string;
  dealSize: number;
  equity: number;
  cashIn: number;
  cashOut: number;
  debt: number;
  totalInvested: number;
  investmentDate: Date;
  businessDescription = '';
  constructor() {}

  convert(data: any) {
    this.id = data.company.id;
    this.name = data.company.name;
    this.shortName = data.company.shortname;
    this.businessDescription = data.company.businessDescription;
    if (data.company.parentGroup != null) {
      this.parentGroup = data.company.parentGroup.name;
    }
    if (data.company.country != null) {
      this.country = data.company.country.name;
    }
    if (data.company.countriesOfOperations != null) {
      data.company.countriesOfOperations.map((country) => {
        if (data.company.countriesOfOperations.indexOf(country) == 0) {
          this.countriesOfOperation += isNil(country.name) ? '' : country.name;
        } else {
          this.countriesOfOperation += `, ${country.name}`;
        }
      });
    }
    if (data.company.sectors != null) {
      data.company.sectors.map((sector) => {
        if (data.company.sectors.indexOf(sector) == 0) {
          this.sector += isNil(sector.name) ? '' : sector.name;
        } else {
          this.sector += `, ${sector.name}`;
        }
      });
    }
    switch (data.company.status) {
      case 'IN_PORTFOLIO': {
        this.status = 'In portfolio';
        break;
      }
      case 'PIPELINE': {
        this.status = 'Pipeline';
        break;
      }
      case 'EXITED': {
        this.status = 'Exited';
        break;
      }
      case 'DEAD': {
        this.status = 'Dead';
        break;
      }
      default: {
        this.status = '';
        break;
      }
    }
    this.website = data.company.website;
    this.auditor = data.company.auditors;
    this.investmentDate = data.company.investmentDate;
    if (data.deal.operationType != null) {
      this.operationType = data.deal.operationType.value;
    }
    if (data.deal.sourceType != null) {
      this.sourceType = data.deal.sourceType.value;
    }
    if (data.deal.firstInvestmentEntity != null) {
      this.dealSize = data.deal.firstInvestmentEntity.investmentSize;
    }
    this.cashIn = data.deal.cashInAmount;
    this.cashOut = data.deal.cashOutAmount;
    // this.debt=data.deal.debt;
    // this.totalInvested=data.deal.totalInvested;
    // this.equity=data.deal.equity;
  }
}
