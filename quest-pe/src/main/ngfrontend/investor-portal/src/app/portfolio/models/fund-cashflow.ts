export class FundCashflow {
  id: number;
  company: string;
  date: Date;
  transactionNature: string;
  amountFcy: number;
  amountLcy: number;
  rate: number;
  description: string;

  constructor() {}

  convert(data: any) {
    this.id = data.id;
    if (data.company != null) {
      this.company = data.company.name;
    }
    this.date = data.date;
    if (data.transactionNature != null) {
      this.transactionNature = data.transactionNature.code;
    }
    this.amountFcy = data.amountInFcy;
    this.amountLcy = data.amountInLcy;
    this.rate = data.exchangeRate;
    this.description = data.description;
  }
}
