import { TableColumn } from '../../utils/models/table-column';

export class CrossFormulaTable {
  public static getTableColumns = (): TableColumn[] => {
    let tableColumns = [
      new TableColumn('Formula Identifier', 'identifier', 'identifier'),
      new TableColumn('Template', 'template', 'template'),
      new TableColumn('Metric', 'metricName', 'metric'),
    ];
    return [...tableColumns];
  };

  public static getFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('identifier', 'identifier');
    fieldMapping.set('template', 'template.name');
    fieldMapping.set('metricName', 'metric.label');
    return fieldMapping;
  }
}
