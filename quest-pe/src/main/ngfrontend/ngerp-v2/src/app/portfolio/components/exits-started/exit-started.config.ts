import { TableColumn } from '../../../utils/models/table-column';

export class TableConfig {
  public static getExitStartedTableColumns = (): TableColumn[] => {
    let tableColumns = [
      new TableColumn('Company', 'deal.company.name', 'companyName'),
      new TableColumn('Date Start Process', 'dateStartProcess', 'dateStartProcess'),
      new TableColumn('Potential', 'potential', 'potential'),
      new TableColumn('Expected Exit Quarter', 'expectedExitQuarter', 'expectedExitQuarter'),
    ];

    return [...tableColumns];
  };

  public static getFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('deal.company.name', 'deal.companyName');
    fieldMapping.set('dateStartProcess', 'dateStartProcess');
    fieldMapping.set('potential', 'potential');
    fieldMapping.set('expectedExitQuarter', 'expectedExitQuarter');

    return fieldMapping;
  }
}
