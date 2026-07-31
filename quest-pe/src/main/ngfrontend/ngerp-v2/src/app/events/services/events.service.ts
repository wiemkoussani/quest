import { Injectable } from '@angular/core';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { BehaviorSubject, Observable, noop } from 'rxjs';
import { FundRaisingEvent } from 'src/app/events/models/fund-raising-event';
import { HttpClient, HttpEvent, HttpRequest } from '@angular/common/http';
import { isNil } from 'lodash';
import { ComponentIdentifierForVisibilityEnum, PageQuery } from 'models-lib';
import { TableConfig } from '../events-config';
import { TranslateService } from '@ngx-translate/core';
import { FeatureToggleService } from '../../utils/services/feature-toggle.service';
import { TableColumn } from '../../utils/models/table-column';
import { TableColumnEditorBackendService } from '../../table/services/table-column-editor-backend.service';

@Injectable({
  providedIn: 'root',
})
export class EventsService extends BaseHttpService {
  displayEventParam: string;
  fundId: BehaviorSubject<number | null> = new BehaviorSubject<number | null>(null);

  constructor(
    private http: HttpClient,
    private translate: TranslateService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private toggle: FeatureToggleService,
  ) {
    super('');
  }

  getEventTableColumns = () => {
    let tableColumns: TableColumn[] = TableConfig.getEventTableColumns(this.toggle);
    let currentDynamicTableType = ComponentIdentifierForVisibilityEnum.EVENTS;
    return this.tableColumnEditorBackendService.getTableColumnsDynamically(currentDynamicTableType, tableColumns);
  };

  public loadEventsPage = (pageRequested: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/fund-raisings/events/page`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params = { ...this.getParams() };
    params.itemPerPage = pageRequested.pageSize;
    params.page = pageRequested.pageNumber;

    !isNil(pageRequested.sortField) ? (params.sortField = pageRequested.sortField) : noop();
    if (!isNil(pageRequested.sortOrder)) {
      params.order = pageRequested.sortOrder == 1 ? 'ASC' : 'DESC';
    }
    if (this.fundId.getValue()) {
      params.fundId = this.fundId.getValue();
    }
    !isNil(pageRequested.groupByField) ? (params.groupByField = pageRequested.groupByField) : noop();
    !isNil(pageRequested.searchTerm) ? (params.searchTerm = pageRequested.searchTerm) : noop();
    options.params = params;

    return this.http.get<Observable<any>>(uri, options);
  };
  getParams() {
    let params: any = {};
    if (!isNil(this.displayEventParam)) {
      params.displayEventParam = this.displayEventParam;
    } else params.displayEventParam = 'all';
    return params;
  }
  public getParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/fund-raisings/event`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public saveFundRaisingEvent(fundRaisingEvent: FundRaisingEvent): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-raisings/events`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, fundRaisingEvent, options);
  }

  public deleteFundRaisingEvent(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-raisings/events/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete<Observable<any>>(uri + id, options);
  }
}
