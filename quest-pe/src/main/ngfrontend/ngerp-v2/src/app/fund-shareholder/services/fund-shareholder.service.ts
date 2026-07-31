import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { Observable } from 'rxjs';
import { FundShareholding } from '../models/fund-shareholding';
import { PageRequest } from '../../utils/models/page-request';

@Injectable({
  providedIn: 'root',
})
export class FundShareholderService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }
  public getShareholders(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-shareholding/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  public getShareholdersPage(id: number, investorName: string, date: Date, page: PageRequest): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-shareholding/funds/${id}/investors`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (date != null) {
      params.date = date;
    }
    if (investorName != null) {
      params.investorName = investorName;
    }
    if (page.pageNumber != null) {
      params.page = page.pageNumber;
    }
    if (page.pageSize != null) {
      params.itemPerPage = page.pageSize;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }
  public getShareholdersbyFundIdAndInvestorId(fundId: number, investorId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-shareholding/fund/${fundId}/investor/${investorId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  public getShareholdersPageAtSpecificRevision(
    id: number,
    revisionId: number,
    date: Date,
    page: PageRequest,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-shareholding/funds/${id}/revision/${revisionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (date != null) {
      params.date = date;
    }
    if (page.pageNumber != null) {
      params.page = page.pageNumber;
    }
    if (page.pageSize != null) {
      params.itemPerPage = page.pageSize;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }
  public getShareholdersPageByInvestorAtSpecificRevision(
    id: number,
    name: string,
    revisionId: number,
    date: Date,
    page: PageRequest,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-shareholding/funds/${id}/investors/revision/${revisionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (date != null) {
      params.date = date;
    }
    if (name != null) {
      params.investorName = name;
    }
    if (page.pageNumber != null) {
      params.page = page.pageNumber;
    }
    if (page.pageSize != null) {
      params.itemPerPage = page.pageSize;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }
  public getParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/fund-shareholding`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public saveShareholder(shareholder: FundShareholding): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-shareholding`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, shareholder, options);
  }

  deleteShareholder = (id: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/fund-shareholding/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete<Observable<any>>(uri + id, options);
  };

  public getPieChartData(id: number, date: Date): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-shareholding/chart/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (date != null) {
      params.date = date;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getPieChartDataByInvestorName(id: number, name: string, date: Date): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-shareholding/chart/${id}/investors`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (date != null) {
      params.date = date;
    }
    if (name != null) {
      params.investorName = name;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }
  public getPieChartDataByInvestorNameAtSpecificRevision(
    id: number,
    name: string,
    revisionId: number,
    date: Date,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-shareholding/chart/${id}/investors/revision/${revisionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (date != null) {
      params.date = date;
    }
    if (name != null) {
      params.investorName = name;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }
  public getPieChartDataAtSpecificRevision(id: number, revisionId: number, date: Date): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-shareholding/chart/${id}/revision/${revisionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (date != null) {
      params.date = date;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }
  verifyDeleteValidation = (fundshareholdingId): Observable<any> => {
    let uri = `${this.baseResourceURI}/fund-shareholding/check-entity-joints/${fundshareholdingId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(uri, options);
  };
}
