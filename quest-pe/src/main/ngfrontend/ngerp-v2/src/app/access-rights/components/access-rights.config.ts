import { TableColumn } from 'models-lib';

export class TableConfig {
  public static getSharingRuleTableColumns = (): TableColumn[] => {
    let tableColumns = [
      new TableColumn('', '', '', null, null, null, 'tab-col-btn', false, false),
      new TableColumn('Name', 'name', 'name'),
      new TableColumn('Description', 'description', 'description'),
    ];
    return [...tableColumns];
  };
  public static getFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('name', 'name');
    fieldMapping.set('description', 'description');
    return fieldMapping;
  }
}
