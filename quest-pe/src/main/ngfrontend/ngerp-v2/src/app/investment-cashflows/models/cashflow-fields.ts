import { FieldOption } from 'models-lib';
import { CashflowListFieldConfiguration } from './CashflowListFieldConfiguration';
import { PositionFields } from './PositionFields';

export class CashflowFields {
  id: number;
  label: string;
  labelKey: string;
  active: boolean;
  sortRank: number;
  fieldType: string;
  formula: string;
  disabled: boolean;
  staticField: boolean;
  options: FieldOption[] = [];
  dependents: any[];
  autoDerived: boolean;
  autoDerivationMode: string;
  cashflowSelectionCriteria: string;
  derivedFrom: string;
  derivedValueFromTheSameInstrument: boolean;
  autoDerivedSourceField: any;
  autoDerivedSourcePositionField: PositionFields;
  autoDerivedTransactionNature: any;
  autoDerivationSelectionField: any;
  transactionTypeFilter: any;
  displayLabel: string;
  cashflowListFieldConfigurations: CashflowListFieldConfiguration[];
  cashflowPositionFieldsLinks: any[];
  principalField: boolean;
  visible: boolean;
}
