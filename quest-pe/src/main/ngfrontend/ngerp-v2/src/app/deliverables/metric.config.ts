import { TableColumn } from '../utils/models/table-column';
import { FeatureToggleService } from '../utils/services/feature-toggle.service';

export class TableConfig {
  constructor(private toggleService: FeatureToggleService) {}
  public static getMetricsTableColumns = (toggle: FeatureToggleService): TableColumn[] => {
    let tableColumns: TableColumn[] = [
      new TableColumn('Company', 'company', 'company'),
      new TableColumn('Category', 'category', 'category'),
      new TableColumn('Period	', 'period.identifier', 'period'),
      new TableColumn('Template', 'templateDto.name', 'template'),
      new TableColumn('Document', 'document.name', 'document'),
    ];
    return tableColumns;
  };

  public static getFieldMapping = (): Map<string, string> => {
    let fieldMapping = new Map();
    fieldMapping.set('company', 'company');
    fieldMapping.set('category', 'category');
    fieldMapping.set('period.identifier', 'period');
    fieldMapping.set('templateDto.name', 'template');
    fieldMapping.set('document.name', 'document');

    return fieldMapping;
  };
}
