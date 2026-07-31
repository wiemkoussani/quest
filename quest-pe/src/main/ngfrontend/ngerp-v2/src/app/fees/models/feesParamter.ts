import { Parameter, Currency } from 'models-lib';

export class FeesParameter {
  currencies: Currency[];
  classifications: Parameter[];
  subTypes: Parameter[];

  constructor() {
    this.currencies = [];
    this.classifications = [];
    this.subTypes = [];
  }
}
