import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { ComponentIdentifierForVisibilityEnum, PageQuery, TableColumn } from 'models-lib';
import { TableColumnEditorBackendService } from '../../table/services/table-column-editor-backend.service';

@Injectable({
  providedIn: 'root',
})
export class ConfigHistoryService extends BaseHttpService {
  customWorkflowId: number;
  constructor(private http: HttpClient, private tableColumnEditorBackendService: TableColumnEditorBackendService) {
    super('');
  }
  getWorkflowDefinitionList = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/workflows/custom-workflows/${this.customWorkflowId}/workflow-history/page`;
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    options.params = params;
    return this.http.get<any>(uri, options);
  };
  static getTableColumns = () => {
    return [
      new TableColumn('Version', 'version', 'version', '', null, '', '', false, false, false, false),
      new TableColumn('Date', 'workflowModificationDate', 'date', '', null, '', '', false, false, false, false),
      new TableColumn(
        'Modification',
        'modification',
        'modification',
        'company',
        null,
        '',
        '',
        false,
        false,
        false,
        false,
      ),
    ];
  };

  getTableColumnsDynamically = () => {
    let tableColumns = ConfigHistoryService.getTableColumns();
    return this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.WORKFLOW_CONFIG,
      tableColumns,
    );
  };
}
