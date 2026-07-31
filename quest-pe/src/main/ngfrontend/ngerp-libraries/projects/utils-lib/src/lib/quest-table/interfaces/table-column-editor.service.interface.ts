import { TableColumn } from 'models-lib';

export interface TableColumnEditorServiceInterface {
  onTableColumnChange(tableColumns: TableColumn[]);
}
