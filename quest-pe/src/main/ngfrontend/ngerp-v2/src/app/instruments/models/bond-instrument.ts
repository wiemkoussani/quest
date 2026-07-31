import { ConversionTerms } from './conversion-terms';
import { InstrumentInfo } from './instrumentInfo';
import { NominalValue } from './nominal-value';

export class BondInstrument extends InstrumentInfo {
  nominalValueSet: NominalValue[];
  conversionTerms: ConversionTerms;
}
