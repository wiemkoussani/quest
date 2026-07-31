import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { noop, Observable } from 'rxjs';
import { isNil } from 'lodash';
import { PageQuery, ComponentIdentifierForVisibilityEnum } from 'models-lib';
import { TableConfig } from '../portfolio.config';
import { TableColumnEditorBackendService } from '../../table/services/table-column-editor-backend.service';
import { FeatureToggleService } from '../../utils/services/feature-toggle.service';

@Injectable({
  providedIn: 'root',
})
export class ExitStartedService extends BaseHttpService {
  constructor(
    private http: HttpClient,
    private toggle: FeatureToggleService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
  ) {
    super('');
  }

  getExitStarteds(itemPerPage: number, page: number): Observable<any> {
    let uri = `${this.baseResourceURI}/portfolios/exit-started-page?itemPerPage=${itemPerPage}&page=${page}`;
    let options = { ...this.options };
    let params: any = {};

    if (itemPerPage !== null) {
      params.itemPerPage = itemPerPage;
    }
    if (page !== null) {
      params.page = page;
    }
    options.params = params;
    options.withCredentials = true;
    return this.http.get<any[]>(uri, options);
  }

  getWatchList = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/portfolios/watch-list-page`;
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    !isNil(requestedPage.sortField) ? (params.sortField = requestedPage.sortField) : noop();
    if (!isNil(requestedPage.sortOrder)) {
      params.order = requestedPage.sortOrder == 1 ? 'ASC' : 'DESC';
    }
    !isNil(requestedPage.groupByField) ? (params.groupByField = requestedPage.groupByField) : noop();
    !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();
    options.params = params;
    options.withCredentials = true;
    return this.http.get<any[]>(uri, options);
  };

  loadExitStartedsPage = (requestedPage: PageQuery) => {
    let uri = `${this.baseResourceURI}/portfolios/exit-started-page`;
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    !isNil(requestedPage.sortField) ? (params.sortField = requestedPage.sortField) : noop();
    if (!isNil(requestedPage.sortOrder)) {
      params.order = requestedPage.sortOrder == 1 ? 'ASC' : 'DESC';
    }
    !isNil(requestedPage.groupByField) ? (params.groupByField = requestedPage.groupByField) : noop();
    !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();
    options.params = params;
    options.withCredentials = true;
    return this.http.get<any[]>(uri, options);
  };
  getWatchListTableColumns = () => {
    let tableColumns = TableConfig.getWatchListTableColumns(this.toggle);
    return this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.WATCHLIST,
      tableColumns,
    );
  };
}
