import { FinancialStatementTypeEnum } from './financial-statement-type.enum';
import { FundName } from 'models-lib';

export class FinancialStatement {
  id: number;
  issueDate: Date;
  type: FinancialStatementTypeEnum;
  fund: FundName;

  constructor() {}
}
