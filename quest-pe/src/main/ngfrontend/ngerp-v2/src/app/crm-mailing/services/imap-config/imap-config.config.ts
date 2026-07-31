import { TableColumn } from 'models-lib';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { TranslateService } from '@ngx-translate/core';

export class TableConfig {
  public static host = 'IMAP_CONFIG.TABLE.HOST';
  public static port = 'IMAP_CONFIG.TABLE.PORT';
  public static protocol = 'IMAP_CONFIG.TABLE.PROTOCOL';
  public static domain = 'IMAP_CONFIG.TABLE.DOMAIN';

  public static getConfigsTableColumns(): TableColumn[] {
    return [
      new TableColumn(this.host, 'host', 'host', null, null, '', '', false, false, false, false, '', true),
      new TableColumn(this.port, 'port', 'port', null, null, '', '', false, false, false, false, '', true),
      new TableColumn(this.protocol, 'protocol', 'protocol', null, null, '', '', false, false, false, false, '', true),
      new TableColumn(this.domain, 'domain', 'domain', null, null, '', '', false, false, false, false, '', true),
    ];
  }

  public static getFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('host', 'host');
    fieldMapping.set('port', 'port');
    fieldMapping.set('protocol', 'protocol');
    fieldMapping.set('domain', 'domain');
    return fieldMapping;
  }

  p;
}
