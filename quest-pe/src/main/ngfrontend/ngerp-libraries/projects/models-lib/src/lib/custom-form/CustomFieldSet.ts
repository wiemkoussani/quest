import { CustomField } from './CustomField';
import { VisibilityConfiguration } from './visibility-configuration';

export class CustomFieldSet {
  id: number;
  htmlId: string;
  fieldsetName: string;
  order: number;
  staticFieldset: boolean;
  fields: CustomField[] = [];
  visibilityConfiguration: VisibilityConfiguration;
  invisible: boolean;
}
