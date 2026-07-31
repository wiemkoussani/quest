import { Parameter } from 'models-lib';

export class InvestmentType extends Parameter {
  investmentType: string;

  constructor() {
    super();
    this.active = true;
  }
}
