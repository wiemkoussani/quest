import { MultiCurrencyAmount } from './multi-currency-amount';
import { PositionFields } from './PositionFields';

export class PositionFieldValues {
  positionField!: PositionFields;
  quantityValue!: number;
  amountValue!: MultiCurrencyAmount;
}
