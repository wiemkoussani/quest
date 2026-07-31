import { Fund } from 'models-lib';
import { Drawdown } from './drawdown';

export class NoticeFilter {
  funds: Fund[];
  fromDate: Date;
  toDate: Date;
  drawdowns: Drawdown[] = [];

  constructor() {
    this.funds = [];
    this.drawdowns = [];
  }
}
