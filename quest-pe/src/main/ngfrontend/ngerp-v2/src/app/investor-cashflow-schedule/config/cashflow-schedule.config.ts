import { TableColumn } from 'src/app/utils/models/table-column';

export class TableConfig {
  public static getInvestorScheduleColumns = (): TableColumn[] => {
    let investorScheduleTableColumns: TableColumn[] = [
      new TableColumn('Date', 'date', 'date'),
      new TableColumn('Overall CF', 'overallAmount', 'overallAmount'),
    ];

    return investorScheduleTableColumns;
  };

  public static getFieldMapping = (): Map<string, string> => {
    let fieldMapping = new Map();
    fieldMapping.set('name', 'name');
    fieldMapping.set('fundStatus.value', 'fundStatus.value');
    return fieldMapping;
  };
}
