import { isNil } from 'lodash';
import { noop } from 'rxjs';

export class ActivityFilter {
  date: Date;
  funds: number[] = [];
  investors: number[] = [];

  constructor(date?: Date, funds?: any[], investors?: any[]) {
    !isNil(date) ? (this.date = date) : noop();
    if (!isNil(funds)) {
      funds.map((fund) => this.funds.push(fund.id));
    }
    if (!isNil(investors)) {
      investors.map((investor) => this.investors.push(investor.id));
    }
  }
}
