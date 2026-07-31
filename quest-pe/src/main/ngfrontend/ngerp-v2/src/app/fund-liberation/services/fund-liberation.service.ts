import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { PageRequest } from '../../utils/models/page-request';
import { BehaviorSubject, noop, Observable } from 'rxjs';
import { PageQuery } from 'models-lib';
import { isNil } from 'lodash';

@Injectable({
  providedIn: 'root',
})
export class FundLiberationService extends BaseHttpService {
  ruleId: BehaviorSubject<number | null> = new BehaviorSubject<number | null>(null);
  applyAccessRights: BehaviorSubject<boolean | null> = new BehaviorSubject<boolean | null>(null);
  fundId: number;
  date: Date;
  isGlobal: boolean;
  constructor(private http: HttpClient) {
    super('');
  }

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
  public getSubFundsPage = (requestedPage: PageQuery): Observable<any> => {
    let uri;
    if (!this.isGlobal) {
      uri = `${this.baseResourceURI}/sub-fund/${this.fundId}`;
    } else {
      uri = `${this.baseResourceURI}/sub-fund/page/all`;
    }
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (requestedPage.pageNumber != null) {
      params.page = requestedPage.pageNumber;
    }
    if (requestedPage.pageSize != null) {
      params.itemPerPage = requestedPage.pageSize;
    }
    params = { ...params, ...this.getPageParams() };
    !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();

    !isNil(requestedPage.sortField) ? (params.sortField = requestedPage.sortField) : noop();

    if (!isNil(requestedPage.sortOrder)) {
      params.order = requestedPage.sortOrder == 1 ? 'ASC' : 'DESC';
    }
    !isNil(requestedPage.groupByField) ? (params.groupByField = requestedPage.groupByField) : noop();

    if (this.date != null) {
      params.date = this.date;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  };
  public getSubFundsListByFundId(fundId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/sub-fund/fund/${fundId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  public getSubFundsList(): Observable<any> {
    let uri = `${this.baseResourceURI}/sub-fund/all`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
}
