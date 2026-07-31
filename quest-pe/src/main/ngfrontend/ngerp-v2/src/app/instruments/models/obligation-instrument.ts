import { InstrumentInfo } from './instrumentInfo';
import { InterestDueDate } from './interest-due-date';
import { NominalValue } from './nominal-value';
import { Option } from './option';
import { RepaymentDate } from './repayment-date';
import { VotingRight } from './voting-right';

export class ObligationInstrument extends InstrumentInfo {
  nominalValues: NominalValue[];
  interestDueDates: InterestDueDate[];
  repaymentDates: RepaymentDate[];
}
