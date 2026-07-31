import { GrantCharacteristics } from './grant-characteristics';
import { InstrumentInfo } from './instrumentInfo';
import { InterestDueDate } from './interest-due-date';
import { OtherInfo } from './other-info';
import { RepaymentDate } from './repayment-date';

export class GrantInstrument extends InstrumentInfo {
  grantCharacteristics: GrantCharacteristics;
  otherInfo: OtherInfo;
}
