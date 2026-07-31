import { FinancialStatement } from './financial-statement';
import { FinancialStatementTypeEnum } from './financial-statement-type.enum';

export class FinancialPositionStatement extends FinancialStatement {
  totalAssets: number;
  totalLiabilities: number;
  netAssets: number;
  financialAssets: number;
  receivablesAndRepayments: number;
  cashAndCashEquivalents: number;
  capitalisationOfFormationExpenses: number;
  accruedExpenses: number;
  payables: number;

  constructor() {
    super();
    this.type = FinancialStatementTypeEnum.FINANCIAL_POSITION;
  }
}
