import { Row } from './row';
import { Period } from './period';
import { Cell } from './cell';

export class Company implements Row {
  hAggregation: Cell;
  periods: Period[];
  label: string;
}
