import { Injectable } from '@angular/core';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class ShareholderService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  getCompanyGovernanceCommittees(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/committee-members/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + dealId, options);
  }

  getGovernanceCommittees(comapnyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/committee-members/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + comapnyId, options);
  }

  getCompanyAffiliates(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/affiliates/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + dealId, options);
  }
  getCompanyAffiliatesAtSpecificRevision(dealId: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/affiliates/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + dealId}/revision/${revisionId}`, options);
  }
  getAffiliates(companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/affiliates/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + companyId, options);
  }

  public removeAffiliate(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/affiliates/${id}`;
    let options = { ...this.options };
    let params: any = {};
    if (id != null) {
      params.shareholdingId = id;
    }
    options.params = params;
    options.withCredentials = true;
    return this.http.delete(uri, options);
  }

  public getAffiliateParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/affiliate`;
    let options = { ...this.options };
    let params: any = {};
    options.params = params;
    options.withCredentials = true;
    return this.http.get(uri, options);
  }

  saveCompanyDealAffiliate(dealId: number, entity: any): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/affiliates/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri + dealId, entity, options);
  }
  saveCompanyAffiliate(companyId: number, entity: any): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/affiliates/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri + companyId, entity, options);
  }

  saveCompanyDealCommitteeMember(dealId: number, entity: any): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/committee-members/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri + dealId, entity, options);
  }
  saveCompanyCommitteeMember(companyId: number, entity: any): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/committee-members/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri + companyId, entity, options);
  }

  saveHeldHistory(dealId: number, entity: any): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/holding/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(`${uri + dealId}/histories`, entity, options);
  }

  getHeldHistories(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/holding/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + dealId}/histories`, options);
  }

  getHoldingDeatils(companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/holding/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + companyId}/details`, options);
  }
  getHoldingDeatilsAtSpecificRevision(companyId: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/holding/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + companyId}/details/revision/${revisionId}`, options);
  }

  saveHoldingDeatils(companyId: number, details: any): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/holding/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(`${uri + companyId}/details`, details, options);
  }
}
