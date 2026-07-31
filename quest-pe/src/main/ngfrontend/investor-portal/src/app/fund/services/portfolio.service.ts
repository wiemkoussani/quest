import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../shared/services/base-http.service';
import { ResultWrapper } from '../../shared/models/result-wrapper.model';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { FundName } from '../../shared/models/fund-name';
import { isNil } from 'lodash';

@Injectable()
export class FundPortfolioService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public getPortfolioByInvestor(fundId: number, lfcy: number, date: any): Observable<any> {
    let uri = `${this.baseResourceURI}/portal-deals/inv-portal/investor/portfolios/funds`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (fundId != null) {
      params.fundId = fundId;
    }
    if (date != null) {
      params.date = date;
    }
    if (lfcy != null) {
      params.fcy = lfcy;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getAllPortfolioByInvestor(): Observable<any> {
    let uri = `${this.baseResourceURI}/portal-deals/inv-portal/investor/portfolios/all`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public exportFundPortfolios(id: number, parameters: any, searchTerm: string): Observable<any> {
    let uri = `${this.baseResourceURI}/portal-deals/inv-portal/funds/export/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    params.searchTerm = searchTerm;

    if (parameters.date != null) {
      params.date = parameters.date;
    }
    params.fcy = parameters.fcy;

    options.params = params;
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
