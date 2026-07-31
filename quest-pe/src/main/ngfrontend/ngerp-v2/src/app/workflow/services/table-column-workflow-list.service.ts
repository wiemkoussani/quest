import { TableColumn } from '../../utils/models/table-column';

export class TableColumnWorkflowListService {
  public static getTableColumns() {
    return [
      new TableColumn('WORKFLOW.WORKFLOW_NAME', 'name', ''),
      new TableColumn('WORKFLOW.WORKFLOW_DESCRIPTION', 'description', 'description'),
    ];
  }
}
