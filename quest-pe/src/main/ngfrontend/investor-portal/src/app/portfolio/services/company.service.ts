import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../shared/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { FeatureToggleService } from '../../shared/services/feature-toggle.service';

@Injectable({
  providedIn: 'root',
})
export class CompanyService extends BaseHttpService {
  constructor(private http: HttpClient, private featureToggleService: FeatureToggleService) {
    super('');
  }

  public getDealCompanyPortal(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/inv-portal/companies/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + id, options);
  }

  public getCompanyShareholders(id: number): Observable<any> {
    if (this.featureToggleService.isApplicable('INVESTOR_PORTALS_MODE.LIMITED_DATA')) {
      let uri = `${this.baseResourceURI}/shareholding/v2/${id}`;
      let options = { ...this.options };
      options.withCredentials = true;
      const params: any = {};
      params.entityType = 'COMPANY';
      params.isLastEventOnly = true;
      options.params = params;
      return this.http.get<Observable<any>>(uri, options);
    }
    let uri = `${this.baseResourceURI}/companies-shareholding/inv-portal/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + id}/shareholder`, options);
  }

  public getCompanyGovernanceCommittees(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/committee-members/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + id, options);
  }

  public getCompanyAffiliates(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/affiliates/inv-portal/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + id, options);
  }

  public getSummaryMetricsByCompanyId(id: number, category: string): Observable<any> {
    let uri = `${this.baseResourceURI}/company-metric-template-instances/inv-portal/metrics-summary/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.params = { category };
    return this.http.get<Observable<any>>(uri, options);
  }
  getMetricsCategories(): Observable<any> {
    let url = `${this.baseResourceURI}/metric-template-instances/metrics-categories`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }
}
