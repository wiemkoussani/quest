import { Address } from '../crm-contact/Address';
import { SubmittedForm } from '../custom-form/SubmittedForm';

export class Investor {
  id: number;
  about: Text;
  activeDebtInvestorProvider: boolean;
  activePeInvestor: boolean;
  activeVcInvestor: boolean;
  adress: any;
  addresses: Address[] = [];
  africaInvestor: boolean;
  aum: number;
  investorCategory: any;
  countries: any[] = [];
  creationDate: any;
  deletedRelations: number[] = [];
  documents: any[] = [];
  establishmentDate: Date = new Date();
  impactInvestor: boolean;
  investorType: string;
  otherFundExposure: Text;
  placementAgent: any[];
  relations: any[] = [];
  sourcedBy: string;
  status: string;
  website: string;
  investorOwner: any;
  investorOwners: any[];
  confidential: boolean;
  fullAddress: Address = new Address();
  submittedForm: SubmittedForm;

  investorEntity: any;
  investorEntityType: string;
  vehicles: any[];

  constructor() {
    this.placementAgent = [];
    this.confidential = false;
  }

  convertToInvestor(investor) {
    this.id = investor.id;
    this.about = investor.about;
    this.activeDebtInvestorProvider = investor.activeDebtInvestorProvider;
    this.activePeInvestor = investor.activePeInvestor;
    this.activeVcInvestor = investor.activeVcInvestor;
    this.adress = investor.adress;
    this.africaInvestor = investor.africaInvestor;
    this.aum = investor.aum;
    this.investorCategory = investor.investorCategory;
    this.creationDate = investor.creationDate;
    this.deletedRelations = investor.deletedRelations;
    this.documents = investor.documents;
    this.establishmentDate = investor.establishmentDate;
    this.impactInvestor = investor.impactInvestor;
    this.investorType = investor.investorType;
    this.otherFundExposure = investor.otherFundExposure;
    this.relations = investor.relations;
    this.sourcedBy = investor.sourcedBy;
    this.status = investor.status;
    this.website = investor.website;
    this.investorOwner = investor.investorOwner;
    this.investorOwners = investor.investorOwners;
    this.investorEntity = investor.investorEntity;
    this.investorEntityType = investor.investorEntityType;
    this.countries = investor.countries;
    this.placementAgent = investor.placementAgent;
    this.addresses = investor.addresses;
    this.submittedForm = investor.submittedForm;
  }
}
