import { Currency } from 'models-lib';

export class MissionAdvance {
  id: number;
  title: string;
  receivedBefore: Date;
  amount: number;
  currency: Currency;
  status: string;
  attachments: Document[];
  description: string;
  checked: boolean;
  constructor() {
    this.attachments = [];
  }
}
