import { TableColumn } from 'models-lib';

export class TableColumnsWorkflowStatusService {
  public static getColumnsWorkflowStatus() {
    return [
      new TableColumn('Company Status', 'status', 'companyStatus'),
      new TableColumn('Deal Status Interval', 'status', 'dealStatus'),
      new TableColumn('Deal Cardinality', 'status', 'dealCardinality'),
    ];
  }
}
