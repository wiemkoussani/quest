import { isNil } from 'lodash';

export class CoInvestor {
  id: number;
  name: string;
  currency: string;
  amount: number;
  instrument: string;
  sourcedBy: string;

  constructor() {}

  convertToCoInvestor(entity: any) {
    this.id = entity.id;
    if (entity.name != null) {
      this.name = entity.name.name;
    }
    if (entity.currency != null) {
      this.currency = entity.currency.name;
    }
    this.amount = entity.amount;
    this.instrument = isNil(entity.instrumentParam) ? null : entity.instrumentParam.value;
    this.sourcedBy = entity.sourcedBy;
  }
}
