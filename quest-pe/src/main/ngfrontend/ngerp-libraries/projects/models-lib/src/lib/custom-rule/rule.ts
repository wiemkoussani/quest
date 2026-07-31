import { AIUserDto } from '../committee-meeting/user-dto';
import { ComplianceEntity } from './compliance-entity';
import { RuleOperand } from './rule-operand';
import { ComplianceEntityField } from './compliance-entity-field';

export class Rule {
  id: number;
  label: string;
  description: string = '';
  scope: ComplianceEntity;
  operandsList: RuleOperand[] = [];
  subRule: boolean = false;
  user: AIUserDto;
}

export function getFields(rule: Rule, lang: string) {
  if (rule.operandsList.length === 0) {
    return;
  }

  const getDefaultFieldName = (field: ComplianceEntityField) => field.fieldName;

  const getCustomFieldName = (field: ComplianceEntityField) =>
    lang === 'en' ? field.customField.fieldName : field.customField.frenchFieldName;

  const getFieldName = (field: ComplianceEntityField) =>
    field.customField == null ? getDefaultFieldName(field) : getCustomFieldName(field);

  let result = getFieldName(rule.operandsList[0].field);

  for (let i = 1; i < rule.operandsList.length; i++) {
    result += `, ${getFieldName(rule.operandsList[i].field)}`;
  }

  return result;
}
