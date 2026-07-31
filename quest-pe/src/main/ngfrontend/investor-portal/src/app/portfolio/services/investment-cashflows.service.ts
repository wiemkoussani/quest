import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../shared/services/base-http.service';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';

@Injectable({
  providedIn: 'root',
})
export class InvestmentCashflowsService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public getDealDetails(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/portal-deals/inv-portal/deals/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + id, options);
  }

  public getFundCashflowByFundIdAndCompanyId(fundId: number, companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/portal-deals/inv-portal/funds/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + fundId}/companies/${companyId}`, options);
  }

  public getLastValuation(fundId, companyId): Observable<any> {
    let uri = `${this.baseResourceURI}/portal-deals/inv-portal/funds/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + fundId}/companies/${companyId}/last-valuation`, options);
  }
}
