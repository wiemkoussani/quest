import { MultiCurrencyAmount } from './multi-currency-amount';

export class CashflowValues {
  totalValuePerShareExitCommitted: number = 0;
  quantityOfSharesExitedCommitted: number = 0;
  transactionFeeDueNet = new MultiCurrencyAmount();
  dividendsDueNet = new MultiCurrencyAmount();
  boardAllowanceFeeDueNet = new MultiCurrencyAmount();
}
