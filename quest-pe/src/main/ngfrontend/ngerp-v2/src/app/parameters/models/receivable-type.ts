import { Parameter } from 'models-lib';
import { InvestmentCashflowType } from './investment-cashflow-type';

export class ReceivableType {
  type: Parameter;
  correspondantCashflowType: InvestmentCashflowType;
  correspondantInvestorCashflowType: InvestmentCashflowType;
  constructor() {
    this.type = new Parameter();
    this.correspondantCashflowType = new InvestmentCashflowType();
  }
}
