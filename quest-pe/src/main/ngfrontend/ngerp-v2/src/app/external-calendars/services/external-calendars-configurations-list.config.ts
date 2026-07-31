import { TableColumn } from 'models-lib';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { TranslateService } from '@ngx-translate/core';

export class TableConfig {
  public static configName = 'EXTERNAL_CONFIG.TABLE.NAME';
  public static provider = 'EXTERNAL_CONFIG.TABLE.PROVIDER';
  public static date = 'EXTERNAL_CONFIG.TABLE.DATE';
  public static specificCalendarName = 'EXTERNAL_CONFIG.TABLE.SPECIFIC_NAME';
  public static description = 'EXTERNAL_CONFIG.TABLE.DESCRIPTION';
  public static relatedConfiguration = 'EXTERNAL_CONFIG.TABLE.RELATED_CONFIG';

  public static getConfigsTableColumns(): TableColumn[] {
    return [
      new TableColumn(this.configName, 'name', 'name', null, null, '', '', false, false, false, false, '', true),
      new TableColumn(this.provider, 'provider', 'provider', null, null, '', '', false, false, false, false, '', true),
      new TableColumn(
        this.date,
        'creationDate',
        'creationDate',
        null,
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        true,
      ),
    ];
  }

  public static getFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('name', 'name');
    fieldMapping.set('provider', 'provider');
    fieldMapping.set('creationDate', 'creationDate');
    return fieldMapping;
  }

  public static getPickedColumnsTableColumns(): TableColumn[] {
    return [
      new TableColumn(this.configName, 'name', 'name', null, null, '', '', false, false, false, false, '', true),
      new TableColumn(this.provider, 'provider', 'provider', null, null, '', '', false, false, false, false, '', true),
      new TableColumn(
        this.specificCalendarName,
        'specificCalendarName',
        'specificCalendarName',
        null,
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        true,
      ),
      new TableColumn(
        this.description,
        'description',
        'description',
        null,
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        true,
      ),
      new TableColumn(
        this.relatedConfiguration,
        'thirdPartyConfiguration.name',
        'thirdPartyConfiguration.name',
        null,
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        true,
      ),
    ];
  }
  public static getPickedCalendarsFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('name', 'name');
    fieldMapping.set('provider', 'provider');
    fieldMapping.set('specificCalendarName', 'specificCalendarName');
    fieldMapping.set('description', 'description');
    fieldMapping.set('thirdPartyConfiguration.name', 'thirdPartyConfiguration.name');
    return fieldMapping;
  }
}
