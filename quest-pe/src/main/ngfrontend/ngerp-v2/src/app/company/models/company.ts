import { Parameter, AfricinvestEntity, ContactInfo } from 'models-lib';
import { isNil } from 'lodash';
import { Contact } from '../../fund/models/contact';

export class Company {
  africinvestSector: Parameter;
  businessDescription: string;
  companyStatus: string;
  country: any;
  financialESGSector: Parameter;
  id: number;
  identificationDate: Date;
  name: string;
  office: any;
  parentGroup: AfricinvestEntity;
  auditors: AfricinvestEntity;
  statusCompany: Parameter;
  shortName: string;
  alias: string;
  sectors: any[];
  identificationYear: number;
  description: string;
  telephones: ContactInfo[] = [];
  deletedInfos: number[] = [];
  financialsCurrency: any;
  currency: any;
  sectorsDisplayName: string = '';
  sectorNames: string[] = [];
  companyOwners: any[];
  companyIndustries: any[] = [];
  sectorList: any[] = [];
  governorate: any;
  delegation: any;
  contact: AfricinvestEntity;
  confidential: boolean;
  tags: any[] = [];
  legalForm: any;
  constructor() {
    this.sectors = [];
    this.confidential = false;
  }

  convertToCompany(entity) {
    this.name = entity.name;
    this.country = entity.country ? entity.country : '-';
    this.currency = entity.currency ? entity.currency.name : '-';
    this.financialsCurrency = entity.financialsCurrency ? entity.financialsCurrency.name : '-';
    this.id = entity.id;
    this.office = entity.office;
    this.sectors = entity.sectors;
    this.businessDescription = entity.businessDescription;
    this.africinvestSector = entity.africinvestSector;
    this.companyOwners = entity.companyOwners;
    this.contact = entity.contact;
    if (this.sectors.length !== 0) {
      this.sectors.map((sector) => {
        this.sectorNames.push(sector.sectorDto.name);
        let sectorName = `${sector.sectorDto.name}.` + `\n`;
        this.sectorsDisplayName += sectorName;
      });
    } else {
      this.sectorsDisplayName = '-';
    }
    isNil(entity.companyIndustries)
      ? (this.companyIndustries = [])
      : (this.companyIndustries = entity.companyIndustries);
  }
}
