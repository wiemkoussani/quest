import { Injectable } from '@angular/core';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { Company } from '../models/company';
import { HttpClient } from '@angular/common/http';
import { UserProfile } from '../models/user';
import { Observable } from 'rxjs';
import { companyProfileMetricConfig } from '../models/companyProfileMetricconfig';
import { isNil } from 'lodash';

@Injectable({
  providedIn: 'root',
})
export class ProfilesService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public addCompanyProfile(company: Company): Observable<any> {
    let url = `${this.baseResourceURI}/company-profiles`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Company>(url, company, options);
  }

  public getCompanyProfiles(): Observable<any> {
    let url = `${this.baseResourceURI}/company-profiles`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }

  public addUserProfile(user: UserProfile): Observable<any> {
    let url = `${this.baseResourceURI}/user-profiles`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<UserProfile>(url, user, options);
  }

  public getUserProfiles(): Observable<any> {
    let url = `${this.baseResourceURI}/user-profiles`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }

  public deleteCompanyProfile(id: number): Observable<any> {
    let url = `${this.baseResourceURI}/company-profiles/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete<any>(url, options);
  }

  public deleteUserProfile(id: number): Observable<any> {
    let url = `${this.baseResourceURI}/user-profiles/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete<any>(url, options);
  }

  public getAllRoles(): Observable<any> {
    let url = `${this.baseResourceURI}/user-profiles/roles`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }

  public getAllConfiguration(): Observable<any> {
    let url = `${this.baseResourceURI}/profiles/configurations`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }

  public getParameterConfiguration(category: string, companyId?: number): Observable<any> {
    let url = `${this.baseResourceURI}/profiles/configurations/parameters/${category}`;
    const params: any = {};
    let options = { ...this.options };
    params.companyId = isNil(companyId) ? -1 : companyId;
    options.params = params;
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }

  public deleteConfiguration(id: number): Observable<any> {
    let url = `${this.baseResourceURI}/profiles/configurations/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete<any>(url, options);
  }

  public saveConfiguration(configuration: companyProfileMetricConfig): Observable<any> {
    let url = `${this.baseResourceURI}/profiles/configurations`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<UserProfile>(url, configuration, options);
  }

  public verifyCompanyProfileExist(companyProfileId: number): Observable<any> {
    let url = `${this.baseResourceURI}/company-profiles/verify/exist/${companyProfileId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }

  public verifyCompanyProfileNotRelatedToEntities(companyProfileId: number): Observable<any> {
    let url = `${this.baseResourceURI}/company-profiles/verify/not-related-to-entities/${companyProfileId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }
}
