import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, noop, Observable } from 'rxjs';
import { PageQuery } from 'models-lib';
import { isNil } from 'lodash';
import { CompanyFilter } from '../models/CompanyFilter';
import { GrantCompanyTableConfig } from '../grant-company-table.config';
import { TranslateService } from '@ngx-translate/core';
import { FtiGrantTableConfig } from '../grant-table-config';
import { ImportExceptionHistoryFilter } from '../models/ImportExceptionHistoryFilter';
import { ImportExceptionsHistoryTableConfig } from '../import-exceptions-history-table-config';

@Injectable({
  providedIn: 'root',
})
export class ImportExceptionsHistoryServices extends BaseHttpService {
  filter: BehaviorSubject<ImportExceptionHistoryFilter> = new BehaviorSubject<ImportExceptionHistoryFilter>(
    new ImportExceptionHistoryFilter(),
  );
  constructor(private httpClient: HttpClient, private translate: TranslateService) {
    super('');
  }

  getAll(): Observable<any> {
    let uri = `${this.baseResourceURI}/grant/import/exceptions/history`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public loadImportExceptionsHistoryPage = (pageRequested: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/grant/import/exceptions/history/page`;
    let currentFilter = this.filter.getValue();
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    params.itemPerPage = pageRequested.pageSize;
    params.page = pageRequested.pageNumber;

    !isNil(pageRequested.sortField) ? (params.sortField = pageRequested.sortField) : noop();
    if (!isNil(pageRequested.sortOrder)) {
      params.order = pageRequested.sortOrder == 1 ? 'ASC' : 'DESC';
    }
    !isNil(pageRequested.groupByField) ? (params.groupByField = pageRequested.groupByField) : noop();
    !isNil(pageRequested.searchTerm) ? (params.searchTerm = pageRequested.searchTerm) : noop();
    options.params = params;
    return this.httpClient.post<Observable<any>>(uri, currentFilter, options);
  };

  getImportExceptionsHistoryTableColumns = () => {
    return ImportExceptionsHistoryTableConfig.getImportExceptionsHistoryTableColumns(this.translate);
  };
}
