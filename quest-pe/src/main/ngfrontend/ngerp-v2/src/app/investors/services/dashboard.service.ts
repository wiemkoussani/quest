import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { ResultWrapper } from '../../utils/models/result-wrapper.model';
import { DealPortfolio } from '../models/deal-portfolio';

@Injectable({
  providedIn: 'root',
})
export class DashboardService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public getFundsPortfolio(
    page: number = null,
    date: number = null,
    lfcy: number = null,
    itemsPerPage: number = null,
    investorId?: number,
  ) {
    let uri = `${this.baseResourceURI}/funds/portfolios/${investorId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (page != null) {
      params.page = page;
    }
    if (date != null) {
      params.date = date;
    }
    if (lfcy != null) {
      params.fcy = lfcy;
    }
    if (itemsPerPage != null) {
      params.itemPerPage = itemsPerPage;
    }
    options.params = params;
    return this.http.get<ResultWrapper<DealPortfolio>>(uri, options);
  }

  public getSectorPercentageByFundId(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/inv-portal/sector/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + id, options);
  }

  public getcountryOfOperationsPercentageByFundId(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/inv-portal/country-of-operations/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + id, options);
  }

  public getAllCountryPercentageByFund(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/country-region-chart/fund/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + id, options);
  }

  public getCountryRegionPercentageByFundId(id: number, investorId?: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/country-region-chart/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + id}/${investorId}`, options);
  }

  public getMetricsByInvestor(investorId?: number): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/metrics/${investorId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getOverallSectorPercentage(investorId?: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/sector/${investorId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getOverallCountryPercentage(investorId?: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/country-of-operations${investorId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getOverallCountryPercentageByCuttOffDate(investorId?: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/country-region-chart/${investorId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public exportCapitalAccount(investorId?: number) {
    let uri = `${this.baseResourceURI}/dashboards//export/investor-accounts/${investorId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, null, options);
  }

  downloadFile(fileId): Observable<any> {
    let uri = `${this.baseResourceURI}/files/download/`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.responseType = 'blob';
    return this.http.get<any>(uri + fileId, options);
  }
}
