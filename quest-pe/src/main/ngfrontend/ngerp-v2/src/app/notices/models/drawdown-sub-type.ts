import { Drawdown } from './drawdown';
import { DrawdownSubTypeRecord } from './drawdown-sub-type-record';
import { InvestmentCashflowType } from 'src/app/parameters/models/investment-cashflow-type';
import { InvestorCashflowType } from 'src/app/capital-calls-distributions/models/investor-cashflow-type';

export class DrawdownSubType {
  id: number;
  label: string;
  amount: number = 0;
  order: number;
  company: any;
  investorCashflowType: InvestorCashflowType;
  drawdown: Drawdown;
  records: DrawdownSubTypeRecord[] = [];
  recordByInvestor: Map<string, DrawdownSubTypeRecord> = new Map<string, DrawdownSubTypeRecord>();
  allocationType: any;
  constructor() {}
}
