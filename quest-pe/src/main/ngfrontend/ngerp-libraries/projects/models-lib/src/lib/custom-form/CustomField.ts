import { FieldOption } from './FieldOption';
import { CustomFieldTypeEnum } from './CustomFieldTypeEnum';
import { SearchableEntityEnum } from '../utils/SearchableEntityEnum';
import { OverviewFields } from '../parameters/overview-fields';
import { VisibilityConfiguration } from './visibility-configuration';

export class CustomField {
  id: number;
  fieldName: string;
  description: string;
  order: number;
  required: boolean;
  fieldType: CustomFieldTypeEnum;
  relatedTo: SearchableEntityEnum[] = [];
  options: FieldOption[] = [];
  relatedOverviewField: OverviewFields;
  subFields: CustomField[] = [];
  visibilityConfiguration: VisibilityConfiguration;
  updateVisibilityOnChange: boolean = false;
  retrievedOverviewField?: OverviewFields;
  formula?: string;
  formulaDetails?: string;
  htmlId?: string;
  frenchFieldName?: string;
  public static requireOptionFields(field: CustomField) {
    return (
      (field.fieldType === CustomFieldTypeEnum.dropdown ||
        field.fieldType === CustomFieldTypeEnum.multi_select ||
        field.fieldType === CustomFieldTypeEnum.radio) &&
      (!field.options || field.options.length === 0)
    );
  }

  public static requireFieldName(field: CustomField) {
    return (
      !field.fieldName || field.fieldName.trim() === '' || !field.frenchFieldName || field.frenchFieldName.trim() === ''
    );
  }

  public static requireToBeLinked(field: CustomField) {
    return field.fieldType === 'search' && !field.relatedTo;
  }

  public static requireSubFields(field: CustomField) {
    return field.fieldType === 'data_table' && field.subFields.length < 1;
  }
}
