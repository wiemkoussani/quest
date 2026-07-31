export class CashInOut {
  cashIn: boolean;
  cashOut: boolean;
  cashInAmount: number;
  cashOutAmount: number;
  anticipatedOwnership: string;
  cashInOutParams: any[] = [];

  constructor() {
    this.cashInOutParams = [];
  }
}
