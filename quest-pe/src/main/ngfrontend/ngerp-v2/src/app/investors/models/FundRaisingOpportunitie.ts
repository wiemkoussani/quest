import { Investor } from 'models-lib';

export class FundRaisingOpportunitie {
  amount: number;
  fundName: any;
  fundRaisingStatus: any;
  investor: Investor;
  investorStatus: any;
  leadContacts?: any[];
  nextActionDate: number;
  source?: any[];
  todoItems?: any[];
  temperature?: any;
  high: number;
  low: number;

  constructor() {}
}
