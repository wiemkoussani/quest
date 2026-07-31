import { Injectable } from '@angular/core';
import { CompanyDetails, DealCheckDto } from 'models-lib';
import { HttpClient } from '@angular/common/http';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class AboutTheCompanyService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
    super('');
  }

  public saveCompany(company: CompanyDetails, dealId: number): Observable<any> {
    const uri = `${this.baseResourceURI}/deal-companies/${dealId}`;
    const options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, company, options);
  }

  public getCompany(dealId: number): Observable<any> {
    const uri = `${this.baseResourceURI}/deal-companies/`;
    const options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri + dealId, options);
  }
  checkDealNameExistence(dealNameCheckDto: DealCheckDto): Observable<any> {
    const uri = `${this.baseResourceURI}/deals-opportunities/check/name-existence`;
    const options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, dealNameCheckDto, options);
  }
}
