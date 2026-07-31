import { InstrumentInfo } from './instrumentInfo';
import { NominalValue } from './nominal-value';
import { Option } from './option';
import { VotingRight } from './voting-right';

export class ActionInstrument extends InstrumentInfo {
  nominalValues: NominalValue[];
  votingRights: VotingRight[];
  options: Option[];
}
