import { DrawdownSubTypeRecord } from './drawdown-sub-type-record';

export class DrawdownSubTypeDistribution {
  records: DrawdownSubTypeRecord[];
  amount: number;
  allocationtype: any;
  previousRecords: DrawdownSubTypeRecord[];

  constructor(amount: number, allocationtype: any) {
    this.amount = amount;
    this.allocationtype = allocationtype;
    this.records = [];
    this.previousRecords = [];
  }
}
