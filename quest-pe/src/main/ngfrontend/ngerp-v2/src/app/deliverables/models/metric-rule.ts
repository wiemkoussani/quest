import { Company } from 'src/app/profile/models/company';
import { AfricinvestEntity } from 'models-lib';
import { Template } from './template';
import { TemplatePeriod } from './template-period';

export class MetricRule {
  id: number;
  name: string;
  companyProfiles: Company[];
  includedCompanies: AfricinvestEntity[];
  excludedCompanies: AfricinvestEntity[];
  associatedTemplates: TemplatePeriod[];
  overrideable: any;
  replaceable: any;
  forcedVisibility: any;

  constructor() {
    this.companyProfiles = [];
    this.includedCompanies = [];
    this.excludedCompanies = [];
    this.associatedTemplates = [];
    this.overrideable = 'false';
    this.replaceable = 'false';
    this.forcedVisibility = 'false';
  }
}
