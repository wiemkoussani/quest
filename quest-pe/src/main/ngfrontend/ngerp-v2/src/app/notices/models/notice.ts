import { Fund } from 'models-lib';
import { Drawdown } from './drawdown';
import { InvestorName } from 'src/app/investors/models/investor-name';

export class Notice {
  id: number;
  subject: string;
  fund: Fund;
  issueDate: Date;
  dueDate: Date;
  drawdownList: Drawdown[] = [];
  purpose: string;
  contributors: InvestorName[];

  constructor() {
    this.contributors = [];
  }
}
