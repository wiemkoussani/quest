import { DatePipe } from '@angular/common';
import { NumberFormatPipe } from '../../shared/pipes/number-format.pipe';

export class Cashflow {
  datePipe = new DatePipe('en-FR');
  np = new NumberFormatPipe();
  Company: string;
  Date: any;
  TransactionNature: string;
  AmountFcy: any;
  AmountLcy: any;
  ExchangeRate: any;
  NumberShares: any;
  PriceperShare: any;
  Description: string;

  constructor() {}

  convertCashflowDTO(entity): Cashflow {
    let cashflow: Cashflow = new Cashflow();
    cashflow.Company = entity.company.name;
    cashflow.Date = this.datePipe.transform(entity.date, 'dd/MM/yy');
    cashflow.TransactionNature = entity.transactionNature.code;
    cashflow.AmountFcy = this.np.transform(entity.amountInFcy);
    cashflow.AmountLcy = this.np.transform(entity.amountInLcy);
    cashflow.ExchangeRate = this.np.transform(entity.exchangeRate);
    cashflow.NumberShares = this.np.transform(entity.numberOfShares);
    cashflow.PriceperShare = this.np.transform(entity.pricePerShare);
    cashflow.Description = entity.transactionNature.description;
    return cashflow;
  }
}
