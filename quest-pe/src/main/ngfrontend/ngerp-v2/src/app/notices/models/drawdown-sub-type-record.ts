import { DrawdownSubType } from './drawdown-sub-type';
import { InvestorName } from 'src/app/investors/models/investor-name';

export class DrawdownSubTypeRecord {
  id: number;
  drawdownSubType: DrawdownSubType;
  investor: InvestorName;
  checked: boolean;
  amount: number = 0;
  recallable: boolean;
  stats: any;
  showPencil: boolean = false;
  percentageEditMode: boolean = false;
  amountPercentage: number;
  cashflowId: number;

  constructor(
    investor: InvestorName,
    checked?: boolean,
    stats?: any,
    amountPercentage?: number,
    recallable?: boolean,
    id?: number,
    cfId?: number,
  ) {
    this.id = id || null;
    this.cashflowId = cfId || null;
    this.investor = investor;
    this.checked = checked || false;
    this.stats = stats || null;
    this.amountPercentage = amountPercentage || 0;
    this.recallable = recallable || false;
  }
}
