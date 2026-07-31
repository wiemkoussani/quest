import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../shared/services/base-http.service';
import { ResultWrapper } from '../../shared/models/result-wrapper.model';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { FundName } from '../../shared/models/fund-name';

@Injectable()
export class ProfileService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public getFundsByInvestor() {
    let uri = `${this.baseResourceURI}/funds/inv-portal`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<ResultWrapper<FundName>>(uri, options);
  }

  public getFundByInvestor(): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/inv-portal`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getFundsPerformanceByInvestor(): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/inv-portal/performance`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getFundsChartPerformance(cutOffDate: number): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/inv-portal/performance/chart`;
    let params: any = {};
    let options = { ...this.options };
    if (cutOffDate != null) {
      params.date = cutOffDate;
    }
    options.params = params;
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getFundsListByInvestor(cutOffDate: number): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/inv-portal/list`;
    let params: any = {};
    let options = { ...this.options };
    if (cutOffDate != null) {
      params.date = cutOffDate;
    }
    options.params = params;
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getFund(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/inv-portal/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + id, options);
  }

  public getParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/inv-portal/parameters`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getFundContactsByFundId(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-contacts/inv-portal/funds/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + id, options);
  }

  public getFundShareholdingByFundId(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-shareholding/inv-portal/funds/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + id, options);
  }

  public getValuationHistory(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/valuations/funds/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + id, options);
  }

  public getCompaniesByFundId(fundid): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/inv-portal/companies/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + fundid, options);
  }
}
