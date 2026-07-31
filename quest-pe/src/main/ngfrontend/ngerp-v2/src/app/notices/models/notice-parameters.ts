import { FundName } from 'models-lib';

export class NoticeParameters {
  funds: FundName[];

  constructor() {
    this.funds = [];
  }
}
