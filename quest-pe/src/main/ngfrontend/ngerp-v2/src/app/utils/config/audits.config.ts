import { TableColumn } from '../models/table-column';
import { Revision } from '../models/revision';
import { WindowConfig } from 'window-lib';

export const REVISIONS_LIST_CONFIG: WindowConfig = {
  width: 1000,
  title: 'Revisions',
};

export class TableConfig {
  public static getAuditsTableColumns = (): TableColumn[] => {
    let tableColumns = [
      new TableColumn('Operation Type', 'revisionType', 'revType'),
      new TableColumn('Responsible', 'revisionEntity.user', 'user'),
      new TableColumn('Date', 'revisionEntity.revisionDate', 'revisionDate'),
    ];
    return [...tableColumns];
  };

  public static getFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('revisionType', 'revType');
    fieldMapping.set('revisionEntity.user', 'revisionEntity.user');
    fieldMapping.set('revisionEntity.revisionDate', 'revisionEntity.revisionDate');

    return fieldMapping;
  }

  public static converter = (entry): Revision => {
    let convertedRevision: Revision = new Revision();
    convertedRevision = convertedRevision.convertRevisionListDTO(entry);
    return convertedRevision;
  };
}
