import { Injectable } from '@angular/core';
import { ResultWrapper } from '../../shared/models/result-wrapper.model';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { FundName } from '../../shared/models/fund-name';
import { BaseHttpService } from '../../shared/services/base-http.service';
import { CashflowFilter } from '../models/cashflow-filter';
import { isNil } from 'lodash';

@Injectable()
export class CashflowService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public getAllCashflowByInvestor(fundId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/inv-portal/investors/all`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri}?fundId=${fundId}`, options);
  }

  public getCashflowsByFundId(fundId: number, page: number, itemPerPage): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/inv-portal/investors`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (fundId != null) {
      params.fundId = fundId;
    }
    if (page != null) {
      params.page = page;
    }
    if (itemPerPage != null) {
      params.itemPerPage = itemPerPage;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getParameters(isValuation?: boolean): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/fund-cashflows`;
    let options = { ...this.options };
    let params: any = {};
    params.type = isNil(isValuation)
      ? 'investmentCashflow'
      : isValuation
      ? 'valuation'
      : 'investmentCashflow';
    options.params = params;
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public searchCompanies(word: string): Observable<any> {
    let uri = `${this.baseResourceURI}/africinvestEntity/companies`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getFilteredCashflowsPage(filter: CashflowFilter, page: number, itemsPerPage: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/filteredFundCashflow`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (page != null) {
      params.page = page;
    }
    if (itemsPerPage != null) {
      params.itemsPerPage = itemsPerPage;
    }
    options.params = params;
    return this.http.post<Observable<any>>(uri, filter, options);
  }

  public exportFilteredCashflows(filter: CashflowFilter, searchTerm: string) {
    let uri = `${this.baseResourceURI}/fund-cashflows/inv-portal/export/filter`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.searchTerm = searchTerm;
    options.params = params;
    return this.http.post(uri, filter, options);
  }

  public downloadFile(fileId): Observable<any> {
    let uri = `${this.baseResourceURI}/files/download/`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.responseType = 'blob';
    return this.http.get<any>(uri + fileId, options);
  }
}
