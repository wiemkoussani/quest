import { Company } from './company';
import { Template } from 'src/app/deliverables/models/template';

export class companyProfileMetricConfig {
  id: number;
  companyProfile: Company;
  templates: Template[];
  sortColumn: boolean;
  numberOfColumn: number;
  adaptable: boolean;

  constructor() {
    this.templates = [];
    this.sortColumn = true;
    this.adaptable = true;
    this.numberOfColumn = 10;
  }
}
