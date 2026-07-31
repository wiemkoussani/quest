import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../shared/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class EsgService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public getParameters(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/inv-portal/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + id}/portal-fiche-esg`, options);
  }

  public getFicheESG(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/esg/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + id}/fiche`, options);
  }

  public getDealCompanyImpacts(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/dealCompany/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + id}/impacts`, options);
  }

  public getESGActionPlanList(id: number, page: number, itemsPerPage: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/esg/inv-portal/`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (itemsPerPage != null) {
      params.itemPerPage = itemsPerPage;
    }
    if (page != null) {
      params.page = page;
    }
    options.params = params;
    return this.http.get<Observable<any>>(`${uri + id}/action-plan`, options);
  }

  public getESGImpacts(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/impacts/portal/inv-portal/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + id, options);
  }
}
