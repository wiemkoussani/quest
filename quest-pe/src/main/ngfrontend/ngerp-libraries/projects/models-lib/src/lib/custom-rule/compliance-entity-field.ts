import { ComplianceOperator } from './compliance-operator';
import { ComplianceEntityFieldFilter } from './compliance-entity-field-filter';
import { CustomFieldShortcut } from '../custom-form/CustomFieldShortcut';

export class ComplianceEntityField {
  id: number;
  fieldName: string;
  fieldOfEntityType: boolean;
  entityFieldTypes: string[];
  fieldType: string;
  collection: boolean;
  possibleValues: string[] = [];
  fieldOperators: ComplianceOperator[];
  fieldTypeExtendsAfricinvest: boolean;
  enumField: boolean;
  namedEntity: boolean;
  namedEntityWithString: boolean;
  entityName: String;
  parameterTypes: String[];
  filters?: ComplianceEntityFieldFilter[] = [];
  customField?: CustomFieldShortcut;
}
