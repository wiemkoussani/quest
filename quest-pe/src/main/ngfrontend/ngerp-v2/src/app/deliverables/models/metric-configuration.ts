import { Template } from './template';

export class MetricConfiguration {
  id: number;
  nbOfColumns: number;
  sort: any;
  templates: Template[];
  adaptable: any;
  category: string;
  identifiers: string[];
  hiddenIdentifiersForCompanyPortal: string[];
  hiddenIdentifiersForInvestorPortal: string[];
  constructor() {
    this.sort = true;
    this.adaptable = true;
    this.templates = [];
    this.nbOfColumns = 10;
    this.identifiers = [];
    this.hiddenIdentifiersForCompanyPortal = [];
    this.hiddenIdentifiersForInvestorPortal = [];
  }
}
