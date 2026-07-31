import { FundName, Parameter } from 'models-lib';

export class AlertParameters {
  funds: FundName[] = [];
  types: Parameter[] = [];

  constructor() {
    this.funds = [];
    this.types = [];
  }
}
