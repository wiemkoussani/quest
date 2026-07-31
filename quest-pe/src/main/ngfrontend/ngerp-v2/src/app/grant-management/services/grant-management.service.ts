import { Injectable } from '@angular/core';
import { BehaviorSubject, noop, Observable } from 'rxjs';
import { HttpClient, HttpParams } from '@angular/common/http';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { TranslateService } from '@ngx-translate/core';
import { ProjectTableConfig } from '../project-table-config';
import { PageQuery } from 'models-lib';
import { isNil } from 'lodash';
import { ProjectFilter } from '../models/ProjectFilter';
import { FtiGrantTableConfig } from '../grant-table-config';

@Injectable({
  providedIn: 'root',
})
export class GrantManagementService extends BaseHttpService {
  promoterId: number;
  projectId: number;
  filter: BehaviorSubject<ProjectFilter> = new BehaviorSubject<ProjectFilter>(new ProjectFilter());

  constructor(private httpClient: HttpClient, private translate: TranslateService) {
    super('');
  }

  public getFtiGrants(): Observable<any> {
    let uri = `${this.baseResourceURI}/grant/grants/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }
  public getUnlockRequests(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/grant/grants/unlock-requests/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri + id, options);
  }

  public getGrantDates(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/grant/grants/grant-dates/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri + id, options);
  }

  public getGrantByUnlockRequest(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/grant/grants/unlockRequestHistory/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri + id, options);
  }

  getFtiGrantsTableColumns = () => {
    return FtiGrantTableConfig.getFtiGrantsTableColumns(this.translate);
  };

  getPromoterFtiGrantsTableColumns = () => {
    return FtiGrantTableConfig.getPromoterFtiGrantsTableColumns(this.translate);
  };

  public loadFtiGrantsPage = (pageRequested: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/grant/grants/page`;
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

  public loadFtiGrantsPageByPomoter = (pageRequested: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/grant/grants/page/promoter/${this.promoterId}`;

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

  public loadFtiGrantsPageByPoject = (pageRequested: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/grant/grants/page/project/${this.projectId}`;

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

  getGrantsByProject(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/grant/grants/project/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  getGrantsByPromoter(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/grant/grants/promoter/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }
  getGrantsParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/grant`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getGrantsByStatus(status): Observable<any> {
    let uri = `${this.baseResourceURI}/grant/grants/status`;
    let options = { ...this.options };
    let params: any = {};
    params.status = status;
    options.withCredentials = true;
    options.params = params;
    return this.httpClient.get<Observable<any>>(uri, options);
  }
  launchInfrastructureExpensesProcessFirstBLock(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/grant/grants/infrastructure-expenses/launch/first-bloc/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }
  launchInfrastructureExpensesProcessSecondBLock(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/grant/grants/infrastructure-expenses/launch/second-bloc/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  getGrantById(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/grant/grants/${id}`;
    let options = { ...this.options };
    let params: any = {};
    options.withCredentials = true;
    options.params = params;
    return this.httpClient.get<Observable<any>>(uri, options);
  }
}
