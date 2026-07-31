import { CompanyDeal } from './company-deal';
import { CompanyAffiliate } from './company-affiliate';
import { CompanyShareholder } from './company-shareholder';
import { CommitteeMember } from './committee-member';

export class PortfolioCompany {
  id: number;
  name: string;
  parentGroup: string;
  sector: string = '';
  office: string;
  countriesOfOperation: string = '';
  countryHQ: string;
  website: string;
  auditors: any;
  monitoringCategory: string;
  shortName: string;
  status: string;
  address: string;
  businessDescription: string;
  legalForm: string;
  eandsCategory: string;
  dateOfStartOfActivity: Date;
  identificationDate: Date;
  incorporationDate: Date;
  deals: CompanyDeal[] = [];
  affiliates: CompanyAffiliate[] = [];
  shareholders: CompanyShareholder[];
  auditMembers: CommitteeMember[];
  boardDirectors: CommitteeMember[];
  stratMembers: CommitteeMember[];
  remunMembers: CommitteeMember[];

  constructor() {}

  convertToCompany(data: any) {
    this.id = data.id;
    this.name = data.name;
    if (data.parentGroup != null) {
      this.parentGroup = data.parentGroup.name;
    }
    this.sector = '';
    if (data.sectors != null) {
      data.sectors.map((sector) => {
        if (data.sectors.indexOf(sector) == 0) {
          this.sector += sector.name;
        } else {
          this.sector += `, ${sector.name}`;
        }
      });
    }
    if (data.office != null) {
      this.office = data.office.officeName;
    }
    this.countriesOfOperation = '';
    if (data.countriesOfOperations != null) {
      data.countriesOfOperations.map((count) => {
        if (data.countriesOfOperations.indexOf(count) == 0) {
          this.countriesOfOperation += count.name;
        } else {
          this.countriesOfOperation += `, ${count.name}`;
        }
      });
    }

    if (data.country != null) {
      this.countryHQ = data.country.name;
    }
    this.website = data.website;
    this.auditors = data.auditors;
    if (data.monitoringCategory != null) {
      this.monitoringCategory = data.monitoringCategory.value;
    }
    this.shortName = data.shortName;
    switch (data.status) {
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
    this.address = data.address;
    this.businessDescription = data.businessDescription;
    if (data.legalForm != null) {
      this.legalForm = data.legalForm.value;
    }
    if (data.eAndgCategory != null) {
      this.eandsCategory = data.eAndgCategory.value;
    }
    this.dateOfStartOfActivity = data.dateOfStartOfActivity;
    this.identificationDate = data.identificationDate;
    this.incorporationDate = data.incorporationDate;
    if (data.deals != null) {
      this.deals = [];
      data.deals.map((deal) => {
        let compdeal: CompanyDeal = new CompanyDeal();
        compdeal.convertToDeal(deal);
        this.deals.push(compdeal);
      });
    }
  }
}
