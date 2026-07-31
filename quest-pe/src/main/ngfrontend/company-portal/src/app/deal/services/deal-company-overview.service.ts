import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class DealCompanyOverviewService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
    super('');
  }

  public getMainTermsParams(): Observable<any> {
    const uri = `${this.baseResourceURI}/parameters/main-terms-types`;
    const options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public checkDealVisibility(dealId: number): Observable<any> {
    const uri = `${this.baseResourceURI}/deals/deal-view-visibility`;
    const options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, dealId, options);
  }

  public getCompanykeyDateParameters(): Observable<any> {
    const uri = `${this.baseResourceURI}/parameters/company-key-dates`;
    const options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getIcApprovalInstrumentTypes(): Observable<any> {
    const uri = `${this.baseResourceURI}/parameters/ic-approval-instruments`;
    const options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getOverview(dealId: number): Observable<any> {
    const uri = `${this.baseResourceURI}/deal-companies/overview/`;
    const options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri + dealId, options);
  }
  public getAboutCompanyFields(): Observable<any> {
    let uri = `${this.baseResourceURI}/companies-and-deals-opportunities/fields`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }
}
