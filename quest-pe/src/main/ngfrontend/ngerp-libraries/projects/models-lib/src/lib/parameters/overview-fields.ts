import { OverviewFieldsStatusConfiguration } from './overview-fields-status-configuration';
import { MandatoryFieldsEnum } from '../workflow/mandatory-fields-enum.enum';
import { OverviewFieldRelatedFieldSetEnum } from '../utils/OverviewFieldRelatedFieldSetEnum';

export class OverviewFields {
  id: number;
  label: string;
  labelKey: string;

  overviewFieldType: any;
  overviewStatusConfigurationList: OverviewFieldsStatusConfiguration[] = [];
  fieldConfigurationByStatus: Map<string, OverviewFieldsStatusConfiguration> = new Map<
    string,
    OverviewFieldsStatusConfiguration
  >();
  mandatoryFieldsEnum: MandatoryFieldsEnum;
  relatedFieldSetEnum: OverviewFieldRelatedFieldSetEnum;
  isCustomField: boolean = false;
  relatedCustomFieldsetName: string;
  constructor() {}
}
