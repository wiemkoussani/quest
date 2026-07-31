import { TemplatePeriod } from './template-period';

export class MetricRule {
  id: number;
  name: string;
  companyProfiles: any[];
  includedCompanies: any[];
  excludedCompanies: any[];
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
