import { InstrumentTerm } from './instrument-term';
import { InstrumentInfo } from './instrumentInfo';
import { InvestVehicleVotingRight } from './invest-vehicule-voting-right';
import { SpecialRightsAndTerms } from './special-rights-and-terms';

export class InvestVehicleActionInstrument extends InstrumentInfo {
  instrumentTerm: InstrumentTerm;
  investVehicleVotingRights: InvestVehicleVotingRight[];
  specialRightsAndTerms: SpecialRightsAndTerms[];
}
