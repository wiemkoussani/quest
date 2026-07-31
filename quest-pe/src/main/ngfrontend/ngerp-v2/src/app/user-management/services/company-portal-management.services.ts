import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { Company } from 'models-lib';

@Injectable()
export class CompanyportalmanagmentService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public getCompanyUsers(): Observable<any> {
    let uri = `${this.baseResourceURI}/users/company-portal`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public companyPortalUsernameValidation(data: String): Observable<any> {
    let uri = `${this.baseResourceURI}/users/company-portal/check/name`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, data, options);
  }

  public getCompanyUserById(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/users/company-portal/${id}`;
    let options = { ...this.options };
    let params: any = {};
    if (id != null) params.id = id;
    options.params = params;
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public postCompanyUser(company: Company): Observable<any> {
    let uri = `${this.baseResourceURI}/users/company-portal`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, company, options);
  }
  public deleteCompanyUser(id: number): Observable<{}> {
    let uri = `${this.baseResourceURI}/users/company-portal/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete(uri + id, options);
  }
  public getFoundCompany(word: string): Observable<any> {
    let uri = `${this.baseResourceURI}/africinvest-entities/companies`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri}?` + `word=${word}`, options);
  }
}
