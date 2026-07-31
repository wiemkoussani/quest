import { TableColumn } from '../utils/models/table-column';

export class TableConfig {
  public static getRuleOperandTableColumns = (): TableColumn[] => {
    let tableColumns = [
      new TableColumn('Field', 'field', 'Field'),
      new TableColumn('Operator', 'operator', 'Operator'),
      new TableColumn('Values', 'values', 'Values'),
    ];
    return [...tableColumns];
  };

  public static getFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('field', 'field');
    fieldMapping.set('operator', 'operator');
    fieldMapping.set('values', 'values');
    return fieldMapping;
  }
}
