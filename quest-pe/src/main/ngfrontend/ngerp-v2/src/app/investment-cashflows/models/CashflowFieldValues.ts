import { CashflowFields } from './cashflow-fields';
import { CashflowFieldSingularValue } from './CashflowFieldSingularValue';

export class CashflowFieldValues {
  id: number;
  cashflowField: CashflowFields;
  values: CashflowFieldSingularValue[];
}
