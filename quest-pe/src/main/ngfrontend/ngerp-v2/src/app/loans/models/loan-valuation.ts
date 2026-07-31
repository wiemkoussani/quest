import { LoanPortion } from './loan-portion';
import { Loan } from './loan';

export class LoanValuation {
  previousPortion: LoanPortion;
  nextPortion: LoanPortion;
  valuationDate: Date;

  constructor() {}
}
