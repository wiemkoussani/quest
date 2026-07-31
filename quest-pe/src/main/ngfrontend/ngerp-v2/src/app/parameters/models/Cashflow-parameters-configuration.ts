import { InvestmentCashflowType } from './investment-cashflow-type';
import { CashflowFieldsConfiguration } from './cashflow-fields-configuration';

export class CashflowParametersConfiguration {
  id: number;
  mandatory: boolean;
  displayed: boolean;
  transactionNature: InvestmentCashflowType;
  associatedField: CashflowFieldsConfiguration;
  dataMap: any;

  constructor() {
    this.mandatory = false;
    this.displayed = false;
  }
}
