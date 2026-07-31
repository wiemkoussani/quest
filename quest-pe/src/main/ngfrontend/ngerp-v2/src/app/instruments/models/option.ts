import { OptionType } from './option-type.enum';

export class Option {
  id: number;

  fromDate: Date;

  toDate: Date;

  issuer: string;

  optionType: OptionType;

  calculationFormula: string;

  optionCounterParty;
}
