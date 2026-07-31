import { PositionFieldLink } from './position-fields-link';

export class PositionFieldsConfiguration {
  transactionId: number;
  transactionNature: any;
  cashflowField: any;
  positionFieldsLinks: PositionFieldLink[];

  constructor() {
    this.transactionId = null;
    this.transactionNature = null;
    this.cashflowField = null;
    this.positionFieldsLinks = [];
  }
}
