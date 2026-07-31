import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../shared/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { ResultWrapper } from '../../shared/models/result-wrapper.model';
import { DealName } from '../../shared/models/deal-name';
import { Observable } from 'rxjs';
import { DealPortfolio } from '../models/deal-portfolio';

@Injectable({
  providedIn: 'root',
})
export class DealService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public getDealsByInvestor() {
    let uri = `${this.baseResourceURI}/portal-deals/inv-portal/investor/deals`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<ResultWrapper<DealName>>(uri, options);
  }

  public getDealPortfoliosByInvestor(
    page: number = null,
    date: number = null,
    lfcy: number = null,
    itemsPerPage: number = null,
  ) {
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

  public getDealDetails(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/portal-deals/inv-portal/deals/details`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.id = id;
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getCoInvestorsList(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/co-investors/inv-portal/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + id, options);
  }

  public getDealCompanyFinancials(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/financials/inv-portal/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + id, options);
  }

  public getDealTeam(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/portal-deals/inv-portal/deal-teams`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.id = id;
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getInvestmentDealTeam(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/portal-deals/inv-portal/deal-teams/investment`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.id = id;
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }
  public getDealPerformance(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/portal-deals/inv-portal/deals/performance/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + id, options);
  }

  public getFilterParameter(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/deals/filter`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }
}
