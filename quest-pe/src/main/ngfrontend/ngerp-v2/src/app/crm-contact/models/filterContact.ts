import { AfricinvestEntity } from 'models-lib';
import { isNil } from 'lodash';

export class FilterContact {
  firstName: string = '';
  lastName: string = '';
  employedBy: AfricinvestEntity[] = [];
  types: any[] = [];
  locations: any[] = [];
  relatedTo: AfricinvestEntity[] = [];
  tags: AfricinvestEntity[] = [];
  relatedCompanyInvestor: AfricinvestEntity[] = [];
  categories: any[] = [];
  investorContacts: boolean;
  ruleId: number;
  officesInCharge: any[] = [];
  linkedTo: any[] = [];
  jobTitles: any[] = [];
  otherJobTitle: string = '';
  mainContactsByCompanies: number[] = [];
  applyAccessRights: boolean;

  constructor(filter?) {
    if (!isNil(filter)) {
      this.firstName = filter.firstName;
      this.lastName = filter.lastName;
      this.employedBy = filter.employedBy;
      this.types = filter.types;
      this.locations = filter.locations;
      this.relatedTo = filter.relatedTo;
      this.tags = filter.tags;
      this.relatedCompanyInvestor = filter.relatedCompanyInvestor;
      this.categories = filter.categories;
      this.investorContacts = filter.investorContacts;
      this.ruleId = filter.ruleId;
      this.officesInCharge = filter.officesInCharge;
      this.linkedTo = filter.linkedTo;
      this.jobTitles = filter.jobTitles;
      this.otherJobTitle = filter.otherJobTitle;
      this.mainContactsByCompanies = filter.mainContactsByCompanies;
      this.applyAccessRights = filter.applyAccessRights;
    }
  }
}
