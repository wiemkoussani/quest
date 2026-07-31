import { TableColumn } from '../utils/models/table-column';

export class TableConfig {
  public static getProcessTableColumns = (): TableColumn[] => {
    let tableColumns = [
      new TableColumn('Name', 'name', 'name'),
      new TableColumn('Workflow', 'workflow', 'workflow'),
      new TableColumn('Description', 'description', 'description'),
    ];
    return [...tableColumns];
  };

  public static getFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('name', 'name');
    fieldMapping.set('workflow', 'workflow');
    fieldMapping.set('description', 'description');
    return fieldMapping;
  }
}
