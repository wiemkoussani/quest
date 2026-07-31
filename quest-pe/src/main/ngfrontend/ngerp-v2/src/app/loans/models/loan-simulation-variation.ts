import { LoanPortion } from './loan-portion';
import { Loan } from './loan';
import { SubmittedForm } from 'models-lib';

export class LoanSimulationVariation {
  portions: LoanPortion[];
  firstPortionModifiedIndex: number;
  loan: Loan;
  deletedPortions: number[];
  selectedCurrency: string;
  submittedForm: SubmittedForm;

  constructor() {
    this.portions = [];
    this.deletedPortions = [];
  }
}
