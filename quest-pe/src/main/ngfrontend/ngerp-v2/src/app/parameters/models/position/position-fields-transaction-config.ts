import { CashflowPositionFieldsLink } from './cashflow-position-fields-link';

export class PositionFieldsTransactionConfig {
  id: number;
  transactionNature: any;
  cashflowPositionFieldsLinks: CashflowPositionFieldsLink[];

  constructor() {
    this.id = null;
    this.transactionNature = null;
    this.cashflowPositionFieldsLinks = [];
  }
}
