import { Loan } from './loan';
import { Receivable } from 'src/app/receivables/models/receivable';

export class LoanPortion {
  id: number;
  repaymentDate: Date;
  restCapital: number;
  principal: number;
  periodCoeff: number;
  interestRate: number;
  interestsCapitalization: number;
  interests: number;
  totalRepayment: number;
  totalInterests: number;
  loan: Loan;
  receivableDto: Receivable;

  constructor() {}
}
