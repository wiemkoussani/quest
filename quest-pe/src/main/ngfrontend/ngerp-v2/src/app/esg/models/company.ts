import { AfricinvestEntity } from '../../../../../ngerp-libraries/projects/models-lib/src/lib/utils/africinvest-entity';

export class Company {
  id: number;
  address: string;
  africinvestSector: any;
  alias: string;
  asOfDate: number;
  auditors: any[];
  businessDescription: Text;
  countriesOfOperations: any[];
  country: any;
  currency: any;
  dateOfStartOfActivity: number;
  deals: any[];
  eAndgCategory: any;
  ebitda: number;
  equity: number;
  financialESGSector: any;
  identificationDate: number;
  incorporationDate: number;
  legalFiles: any[];
  legalForm: any;
  monitoringCategory: any;
  name: string;
  netDebt: number;
  netIncome: number;
  numberOfEmployees: number;
  office: any;
  parentGroup: any;
  sectors: any[];
  shareholdingText: Text;
  shortName: string;
  status: string;
  totalAssets: number;
  turnover: number;
  website: string;
  linkedTo: AfricinvestEntity[];

  constructor() {
    this.auditors = [];
    this.countriesOfOperations = [];
    this.deals = [];
    this.legalFiles = [];
    this.sectors = [];
    this.linkedTo = [];
  }

  convertToCompany(data: any) {
    this.id = data.id;
    this.address = data.address;
    this.africinvestSector = data.africinvestSector;
    this.alias = data.alias;
    this.asOfDate = data.asOfDate;
    this.auditors = data.auditors;
    this.businessDescription = data.businessDescription;
    this.countriesOfOperations = data.countriesOfOperations;
    this.country = data.country;
    this.currency = data.currency;
    this.dateOfStartOfActivity = data.dateOfStartOfActivity;
    this.deals = data.deals;
    this.eAndgCategory = data.eAndgCategory;
    this.ebitda = data.ebitda;
    this.equity = data.equity;
    this.financialESGSector = data.financialESGSector;
    this.identificationDate = data.identificationDate;
    this.incorporationDate = data.incorporationDate;
    this.legalFiles = data.legalFiles;
    this.legalForm = data.legalForm;
    this.monitoringCategory = data.monitoringCategory;
    this.name = data.name;
    this.netDebt = data.netDebt;
    this.netIncome = data.netIncome;
    this.numberOfEmployees = data.numberOfEmployees;
    this.office = data.office;
    this.parentGroup = data.parentGroup;
    this.sectors = data.sectors;
    this.shareholdingText = data.shareholdingText;
    this.shortName = data.shortName;
    this.status = data.status;
    this.totalAssets = data.totalAssets;
    this.turnover = data.turnover;
    this.website = data.website;
    this.linkedTo = data.linkedTo;
  }
}
