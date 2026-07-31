import { Injectable } from '@angular/core';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { Action } from 'src/app/actions-steps/models/action';

@Injectable({
  providedIn: 'root',
})
export class ActionsStepsService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public getActionParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/fund-raisings/action`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getActions(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/actions/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + dealId, options);
  }
  public getActionsAtSpecificRevision(dealId: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/actions/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + dealId}/revision/${revisionId}`, options);
  }

  public saveAction(dealId: number, action: Action): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/actions/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri + dealId, action, options);
  }
  public saveCompanyAction(companyId: number, action: Action): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/actions/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri + companyId, action, options);
  }
  public deleteAction(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/actions/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete<Observable<any>>(uri + id, options);
  }

  public getCompanyActions(companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/actions/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + companyId, options);
  }
  public getCompanyActionsAtSpecificRevision(companyId: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/actions/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + companyId}/revision/${revisionId}`, options);
  }

  public getDeletedCompanyActions(companyId: number, revisionNumber: number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/actions/${companyId}/${revisionNumber}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
}
