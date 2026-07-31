import { Company } from 'src/app/investors/models/Company';
import { LoanCategoryEnum } from './LoanCategoryEnum';

export class LoanFilter {
  beneficiaries: any[];
  lenders: any[];
  loanCategory: any;

  constructor() {
    this.beneficiaries = [];
    this.lenders = [];
  }
}
