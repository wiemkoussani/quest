import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../shared/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class OverviewService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public getDealOverview(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/portal-deals/inv-portal/overview/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + id, options);
  }

  public getBoardsOverview(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/portal-deals/inv-portal/overview/board/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + id, options);
  }

  public getFinancialsOverview(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/financials/portal/inv-portal/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + id, options);
  }
}
