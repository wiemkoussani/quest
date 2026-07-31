import { Injectable } from '@angular/core';
import { BaseHttpService } from './base-http.service';
import { ResultWrapper } from '../models/result-wrapper.model';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { FundName } from '../models/fund-name';
import { PortfolioFilter } from 'src/app/portfolio/models/portfolio-filter';

@Injectable()
export class FundService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  /* ------Fund------ */

  public getFundByInvestor() {
    let uri = `${this.baseResourceURI}/funds/inv-portal`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<ResultWrapper<FundName>>(uri, options);
  }

  public getFund(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/inv-portal/`;
    return this.http.get<Observable<any>>(uri + id, this.options);
  }

  public getParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/inv-portal/parameters`;
    return this.http.get<Observable<any>>(uri, this.options);
  }

  public getFundContactsByFundId(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-contacts/inv-portal/funds/`;
    return this.http.get<Observable<any>>(uri + id, this.options);
  }

  public getFundShareholdingByFundId(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-shareholding/inv-portal/funds/`;
    return this.http.get<Observable<any>>(uri + id, this.options);
  }

  public getFundPerformance(fundId: number) {
    let uri = `${this.baseResourceURI}/funds/inv-portal/performance/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<ResultWrapper<FundName>>(uri + fundId, options);
  }

  public getValuationHistory(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/valuations/inv-portal/funds/`;
    return this.http.get<Observable<any>>(uri + id, this.options);
  }

  /* ------Portfolio------ */

  public getPortfolioByInvestor(): Observable<any> {
    let uri = `${this.baseResourceURI}/portal-deals/inv-portal/investor/portfolios`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getFilteredPortfolioPage(
    date: number,
    fcy: number,
    filter: PortfolioFilter,
    page: number,
    itemPerPage: number,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/inv-portal/portfolios/filter`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (date != null) {
      params.date = date;
    }
    if (fcy != null) {
      params.fcy = fcy;
    }

    if (page != null) {
      params.page = page;
    }
    if (itemPerPage != null) {
      params.itemsPerPage = itemPerPage;
    }
    options.params = params;
    return this.http.post<Observable<any>>(uri, filter, options);
  }

  public exportFilteredPortfolios(parameters: any) {
    let uri = `${this.baseResourceURI}/funds/inv-portal/portfolios/filter/export`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, parameters, options);
  }

  downloadFile(fileId): Observable<any> {
    let uri = `${this.baseResourceURI}/files/download/`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.responseType = 'blob';
    return this.http.get<any>(uri + fileId, options);
  }

  /* ------CashFlow------ */

  public getCashflowByInvestor(): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/inv-portal/investors`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  /* ------Valuation------ */

  public getValuationByInvestor(): Observable<any> {
    let uri = `${this.baseResourceURI}/valuations/inv-portal/investors`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public exportFunds(searchTerm: string, cutOffDate): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/inv-portal/investors/export`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.searchTerm = searchTerm;
    params.calculationDate = cutOffDate;
    options.params = params;
    return this.http.post(uri, null, options);
  }

  public getCutOffDate(): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/inv-portal/cut-off-date`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }
}
