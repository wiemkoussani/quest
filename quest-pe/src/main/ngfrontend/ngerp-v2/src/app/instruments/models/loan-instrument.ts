import { InstrumentInfo } from './instrumentInfo';
import { InterestDueDate } from './interest-due-date';
import { RepaymentDate } from './repayment-date';

export class LoanInstrument extends InstrumentInfo {
  interestDueDates: InterestDueDate[];
  repaymentDates: RepaymentDate[];
}
