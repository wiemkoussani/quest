import { NoticeInvestor } from './Notice-investor';
import { Drawdown } from './drawdown';

export class StatsDto {
  investors: NoticeInvestor[];
  drawdowns: Drawdown[];
  fundId: number;
  noticeId: number;
  issueDate: Date;
  fromInput: boolean;

  constructor(
    investors?: NoticeInvestor[],
    drawdowns?: Drawdown[],
    fundId?: number,
    noticeId?: number,
    issueDate?: Date,
    fromInput?: boolean,
  ) {
    this.investors = investors || null;
    this.drawdowns = drawdowns || [];
    this.fundId = fundId || null;
    this.noticeId = noticeId || null;
    this.issueDate = issueDate || null;
    this.fromInput = fromInput || false;
  }
}
