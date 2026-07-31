import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../shared/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ResultWrapper } from '../../shared/models/result-wrapper.model';
import { DealPortfolio } from '../../portfolio/models/deal-portfolio';

@Injectable()
export class DashboardService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public getFundsPortfolio(page: number = null, date: number = null, lfcy: number = null, itemsPerPage: number = null) {
    let uri = `${this.baseResourceURI}/portal-deals/inv-portal/investor/portfolios`;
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

  public getCountryRegionPercentageByFundId(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/inv-portal/country-region-chart/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + id, options);
  }

  public getCompaniesMetrics(): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/inv-portal/companies/metrics`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  public getMetricsByInvestor(): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/inv-portal/metrics`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getOverallSectorPercentage(): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/inv-portal/sector`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getOverallCountryPercentage(): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/inv-portal/country-of-operations`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getOverallCountryPercentageByCuttOffDate(): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/inv-portal/country-region-chart`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public exportCapitalAccount() {
    let uri = `${this.baseResourceURI}/dashboards/inv-portal/export/investor-accounts`;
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
