import { AfricinvestEntity, Parameter } from 'models-lib';

export class FeesFilter {
  funds: AfricinvestEntity[];
  companies: AfricinvestEntity[];
  advisors: AfricinvestEntity[];
  classifications: Parameter[];
  dealId: number;
  revisionId: number;

  constructor() {
    this.funds = [];
    this.companies = [];
    this.advisors = [];
    this.classifications = [];
  }
}
