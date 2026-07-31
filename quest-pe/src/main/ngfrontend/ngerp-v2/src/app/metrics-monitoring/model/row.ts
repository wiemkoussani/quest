import { Period } from './period';
import { Cell } from './cell';

export interface Row {
  hAggregation: Cell;
  periods: Period[];
  label: string;
}
