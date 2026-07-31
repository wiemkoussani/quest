import { LoanCategoryEnum } from 'src/app/loans/models/LoanCategoryEnum';

export class ReceivableFilter {
  beneficiaries: any[];
  lenders: any[];
  invoiceDate: Date;
  locations: any[];
  paymentDate: Date;
  types: any[];
  dealId: number;
  companyId: number;
  revisionId: number;
  readOnly: boolean;
  loanCategory: LoanCategoryEnum;
  constructor() {
    this.beneficiaries = [];
    this.locations = [];
    this.types = [];
    this.lenders = [];
  }
}
