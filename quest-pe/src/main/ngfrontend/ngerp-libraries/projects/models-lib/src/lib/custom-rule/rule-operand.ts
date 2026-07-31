import { ComplianceEntityField } from './compliance-entity-field';
import { ComplianceOperator } from './compliance-operator';
import { Rule } from './rule';
export class RuleOperand {
  id: number;
  field: ComplianceEntityField;
  operator: ComplianceOperator = new ComplianceOperator();
  subRule: Rule;
  values: any[] = [];
  nextOperandOperation: string;
  collectionOperator: string;
  sortRank: number;
}
