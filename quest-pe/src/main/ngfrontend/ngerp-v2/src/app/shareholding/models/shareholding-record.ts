import { Shareholder2 } from './shareholder2';

export class ShareholdingRecord {
  id: number;
  shareholder: Shareholder2;
  numberOfShares: number;
  sharesPercentage: number;
  eventId: number;

  constructor() {
    this.id = null;
    this.shareholder = new Shareholder2();
    this.numberOfShares = null;
    this.sharesPercentage = null;
    this.eventId = null;
  }
}
