import { Company } from 'src/app/investors/models/Company';
import { LoanPortion } from './loan-portion';
import { Fund, SubmittedForm } from 'models-lib';
import { LoanCategoryEnum } from './LoanCategoryEnum';

export class Loan {
  id: number;
  name: string;
  amount: number;
  duration: number;
  ratePercentage: number;
  periodicity: number;
  type: any;
  signatureDate: Date;
  firstPayDate: Date;
  maturityDate: Date;
  comment: Text;
  company: Company;
  beneficiary: any;
  fund: Fund;
  lender: any;
  totalInterests: number;
  capitalizedInterest: any;
  portions: LoanPortion[];
  convertible: boolean;
  currency: any;
  spv: any;
  generateCashflow: boolean;
  category: LoanCategoryEnum;
  submittedForm: SubmittedForm;
  gracePeriod: number;
  regularPayment: boolean;
  datesEffectCalculation: boolean;
  interestCapitalization: boolean;
  permissionLevel: number;
  cashflowPermissionLevel: number;
  irregularLoanPortions: LoanPortion[];

  constructor() {
    this.amount = 0;
    this.duration = 1;
    this.ratePercentage = 0;
    this.periodicity = 1;
    this.gracePeriod = 0;
    this.portions = [];
    this.capitalizedInterest = false;
    this.generateCashflow = false;
    this.datesEffectCalculation = true;
    this.interestCapitalization = false;
    this.regularPayment = true;
    this.irregularLoanPortions = [];
  }
}
