import { TranslateService } from '@ngx-translate/core';
import { Injectable } from '@angular/core';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { BehaviorSubject, noop, Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { PageRequest } from '../../utils/models/page-request';
import { PageQuery, ComponentIdentifierForVisibilityEnum } from 'models-lib';
import { isNil } from 'lodash';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { TableConfig } from '../fund.config';
import { TableColumnEditorBackendService } from '../../table/services/table-column-editor-backend.service';

@Injectable()
export class ActiveFundsService extends BaseHttpService {
  ruleId: BehaviorSubject<number | null> = new BehaviorSubject<number | null>(null);
  applyAccessRights: BehaviorSubject<boolean | null> = new BehaviorSubject<boolean | null>(null);
  constructor(
    private http: HttpClient,
    private featureToggleService: FeatureToggleService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private translate: TranslateService,
  ) {
    super('');
  }

  date: Date = null;

  getActiveFundsTableColumns = () => {
    let tableColumns = TableConfig.getActiveFundsTableColumns(this.featureToggleService);
    return this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.FUND,
      tableColumns,
    );
  };

  getPageParams() {
    let params: any = {};
    if (!isNil(this.ruleId.getValue())) {
      params.ruleId = this.ruleId.getValue();
    } else {
      params.ruleId = -1;
    }

    if (!isNil(this.applyAccessRights.getValue())) {
      params.applyAccessRights = this.applyAccessRights.getValue();
    }

    if (this.date != null) {
      params.date = this.date;
    }
    return params;
  }
  public getActiveFundsPage = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/funds/page`;
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    params = { ...params, ...this.getPageParams() };
    !isNil(requestedPage.sortField) ? (params.sortField = requestedPage.sortField) : noop();
    if (!isNil(requestedPage.sortOrder)) {
      params.order = requestedPage.sortOrder == 1 ? 'ASC' : 'DESC';
    }
    !isNil(requestedPage.groupByField) ? (params.groupByField = requestedPage.groupByField) : noop();
    !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();

    options.params = params;
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  };

  public checkFundExistence = (id: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/funds/check/exist/`;
    let options = { ...this.options };
    let params: any = {};
    options.params = params;
    options.withCredentials = true;
    return this.http.get(uri + id, options);
  };

  public verifieExistence = (id: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/funds/check-entity-joints/`;
    let options = { ...this.options };
    let params: any = {};
    if (id != null) {
      params.id = id;
    }
    options.params = params;
    options.withCredentials = true;
    return this.http.get(uri + id, options);
  };

  public deleteFund = (id: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/funds/`;
    let options = { ...this.options };
    let params: any = {};
    if (id != null) {
      params.id = id;
    }
    options.params = params;
    options.withCredentials = true;
    return this.http.delete(uri + id, options);
  };
  public getAllValuationHistoryDate(): Observable<any> {
    let uri = `${this.baseResourceURI}/valuations/calculate-dates`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }

  public checkFundOwner(fundId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/check/owner`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, fundId, options);
  }

  public hasUpdateAccess = (fundId: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/funds/check/update-operation-access`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, fundId, options);
  };

  public generateDeleteTask = (fundId: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/funds/manual-task`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, fundId, options);
  };

  public getFundLinks = (fundId: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/funds/${fundId}/links`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  };

  public getFundList = (): Observable<any> => {
    let uri = `${this.baseResourceURI}/funds/short-names`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  };
  getSummaryOfFund(fundId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/${fundId}/summary`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
}
