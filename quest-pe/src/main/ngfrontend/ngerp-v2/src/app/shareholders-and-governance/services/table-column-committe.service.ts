import { TableColumn } from 'models-lib';

export class TableColumnCommitteeService {
  public static getCommitteeTableColumns() {
    return [
      new TableColumn('Name', 'Name', 'Name'),
      new TableColumn('Representing', 'Representing', 'Representing'),
      new TableColumn('From', 'From', 'From'),
      new TableColumn('To', 'Name', 'To'),
    ];
  }
}
