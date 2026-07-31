import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { Observable } from 'rxjs';
import { CompanySummary } from 'models-lib';
import { HttpClient } from '@angular/common/http';
import { PageRequest } from '../../utils/models/page-request';

@Injectable({
  providedIn: 'root',
})
export class CompanyService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
    super('');
  }
  checkCompanyNameExistence(name: string): Observable<any> {
    let uri = `${this.baseResourceURI}/companies-opportunities/check/name-existence`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, name, options);
  }
  checkCompanyShortNameExistence(shortName: string): Observable<any> {
    let uri = `${this.baseResourceURI}/companies-opportunities/check/shortname-existence`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, shortName, options);
  }
  checkCompanyNameOrShortNameExistence(obj: any): Observable<any> {
    let uri = `${this.baseResourceURI}/companies-opportunities/check/shortname-or-name-existence`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, obj, options);
  }
  saveCompanySummary(companySummary: CompanySummary): Observable<any> {
    return null;
  }

  getAllCompanies(page: PageRequest): Observable<any> {
    let uri = `${this.baseResourceURI}/companies-opportunities`;
    let options = { ...this.options };
    let params: any = {};

    if (page.pageNumber !== null) {
      params.page = page.pageNumber;
    }
    if (page.pageSize !== null) {
      params.itemPerPage = page.pageSize;
    }
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<any[]>(uri, options);
  }
  getCompanyStatusHistory(companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies-opportunities/history/${companyId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }

  public getCompanyLinks = (companyId: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/companies/${companyId}/links`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  };

  checkCompanyIdExistence(id: any): Observable<any> {
    let uri = `${this.baseResourceURI}/companies-opportunities/check/company-id-existence`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, id, options);
  }
}
