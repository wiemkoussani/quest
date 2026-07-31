import { TableColumn } from '../utils/models/table-column';

export class TableConfig {
  public static getFollowUpTableColumns = (): TableColumn[] => {
    let tableColumns = [
      new TableColumn('Name', 'name', 'name'),
      new TableColumn('Description', 'description', 'description'),
      new TableColumn('Due Date', 'dueDate', 'dueDate'),
      new TableColumn('Status', 'status', 'status'),
    ];
    return [...tableColumns];
  };

  public static getFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('name', 'name');
    fieldMapping.set('description', 'description');
    fieldMapping.set('dueDate', 'dueDate');
    fieldMapping.set('status', 'status');

    return fieldMapping;
  }
}
