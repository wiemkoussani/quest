import { CustomFieldSet } from './CustomFieldSet';
import { SubModuleScopeEnum } from './SubModuleScopeEnum';
import { CustomField } from './CustomField';
import { CustomFormVisibilityMap } from './CustomFormVisibilityMap';

export class CustomForm {
  id: number;
  entityScope: SubModuleScopeEnum;
  fieldSets: CustomFieldSet[] = [];
  deletedFieldsetsIds?: number[] = [];
  deletedFieldsIds?: number[] = [];
  deletedOptionsIds?: number[] = [];
  deletedSubFields?: CustomField[] = [];
  customFormVisibilityMap?: CustomFormVisibilityMap = new CustomFormVisibilityMap();
  parentModule?: string;
}
