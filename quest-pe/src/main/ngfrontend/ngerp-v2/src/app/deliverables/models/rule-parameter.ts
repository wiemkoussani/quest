import { Parameter } from 'models-lib';
import { Company } from '../../profile/models/company';
export class RuleParameters {
  companyProfiles: Company[];
  templates: any[];
  scenarios: Parameter[];
  categories: Parameter[];

  constructor() {
    this.companyProfiles = [];
    this.templates = [];
    this.scenarios = [];
  }
}
