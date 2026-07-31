import { Notice } from './notice';
import { DrawdownSubType } from './drawdown-sub-type';
import { DrawdownDistributionStats } from './drawdown-distribution-stats';
import { DrawdownDistributionState } from './drawdown-distribution-state';

export class Drawdown {
  id: number;
  label: string;
  amount: number = 0;
  orderInNotice: number;
  notice: Notice;
  date: Date;
  drawdownSubTypeList: DrawdownSubType[] = [];
  type: string;
  isStatsVisible: true;
  stats: DrawdownDistributionStats[] = [];
  statsByInvestor: Map<string, DrawdownDistributionStats>;
  state: DrawdownDistributionState;
  constructor() {
    this.statsByInvestor = new Map<string, DrawdownDistributionStats>();
    this.state = new DrawdownDistributionState();
  }
}
