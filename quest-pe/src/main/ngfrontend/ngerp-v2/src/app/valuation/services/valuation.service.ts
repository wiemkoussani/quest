import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient,HttpHeaders } from '@angular/common/http';
import { BehaviorSubject, noop, Observable } from 'rxjs';
import { PageQuery } from 'models-lib';
import { isNil } from 'lodash';
import { TableConfig } from '../valuation-config';
import { FeatureToggleService } from '../../utils/services/feature-toggle.service';

@Injectable({
  providedIn: 'root',
})
export class ValuationService extends BaseHttpService {
  constructor(private http: HttpClient, private toggle: FeatureToggleService) {
    super('');
  }

  public getValuationsPageByfund(fundId: number, page: number, itemPerPage: number): Observable<any> {
    let uri = `${this.baseResourceURI}/valuations/funds/`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (page != null) {
      params.page = page;
    }
    if (itemPerPage != null) {
      params.itemPerPage = itemPerPage;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri + fundId, options);
  }

  public getAllValuationsByfund(fundId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/valuations/allFunds/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + fundId, options);
  }

  public getValuationHistoryDateByFund(fundId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/valuations/calculate-dates/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri + fundId, options);
  }
  public getValuationsPageByfundAtSpecificRevision(
    fundId: number,
    revisionId: number,
    page: number,
    itemPerPage: number,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/valuations/funds/`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (page != null) {
      params.page = page;
    }
    if (itemPerPage != null) {
      params.itemPerPage = itemPerPage;
    }
    options.params = params;
    return this.http.get<Observable<any>>(`${uri + fundId}/revision/${revisionId}`, options);
  }

  public getValuationsPage(requestedPage: PageQuery): Observable<any> {
    let uri = `${this.baseResourceURI}/valuations`;
    let options = { ...this.options };
    options.withCredentials = true;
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
    return this.http.get<Observable<any>>(uri, options);
  }

  public evaluateFund(fundId: number, parameters: any): Observable<any> {
    let uri = `${this.baseResourceURI}/valuations/funds/performance/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri + fundId, parameters, options);
  }

  public saveValuation(fundId: number, valuation: any): Observable<any> {
    let uri = `${this.baseResourceURI}/valuations/funds/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri + fundId, valuation, options);
  }

  public exportValuations() {
    let uri = `${this.baseResourceURI}/valuations/export`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(uri, options);
  }

  public downloadFile(fileId): Observable<any> {
    let uri = `${this.baseResourceURI}/files/download/`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.responseType = 'blob';
    return this.http.get<any>(uri + fileId, options);
  }
  getTableColumns = () => {
    return TableConfig.getGlobalTableColumns(this.toggle);
  };

  public getValuationsGptAnalysis(fundId: number): Observable<any> {
    let uri = this.baseResourceURI + '/valuations/gpt-insight/funds/';
    const options = {
      headers: new HttpHeaders({
          'Content-Type': 'application/json',
      }),
      withCredentials: true,
      responseType: 'text' as 'json'
  };
    return this.http.get<Observable<any>>(uri + fundId, options);
  }
}
