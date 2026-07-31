import { AfricinvestEntity } from 'models-lib';

export class PaymentDetail {
  id: number;
  provider: AfricinvestEntity;
  amount: number;

  constructor() {
    this.provider = new AfricinvestEntity();
    this.amount = 0.0;
  }
}
