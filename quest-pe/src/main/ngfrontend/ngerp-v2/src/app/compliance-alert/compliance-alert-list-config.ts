import { TableColumn } from '../utils/models/table-column';

export class TableConfig {
  public static getRuleTableColumns = (): TableColumn[] => {
    let tableColumns = [
      new TableColumn('Name', 'name', 'Name'),
      new TableColumn('Scope', 'scope', 'Scope'),
      new TableColumn('Rule of activation', 'rule', 'Rule'),
      new TableColumn('Assignee', 'assignees', 'Assignee'),
      new TableColumn('Description', 'description', 'Description'),
    ];
    return [...tableColumns];
  };

  public static getFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('name', 'name');
    fieldMapping.set('scope', 'scope');
    fieldMapping.set('rule', 'rule');
    fieldMapping.set('assignees', 'assignees');
    fieldMapping.set('description', 'description');
    return fieldMapping;
  }
}
