import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { BaseHttpService } from '../../utils/services/base-http.service';
@Injectable({
  providedIn: 'root',
})
export class TeamService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
    super('');
  }
  public getDealTeam(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-teams`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(`${uri}?id=${id}`, options);
  }
  public saveDealTeam(id: number, dealTeam: any): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-teams?id=${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, dealTeam, options);
  }

  public getDealParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/deal-teams`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }
  public getOffices(): Observable<any> {
    let uri = `${this.baseResourceURI}/offices`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }
  public getDealTeamParametersByOffice(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/deal-teams/default`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(`${uri}?id=${id}`, options);
  }
  public saveDealTeamParameters(office: any): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-teams/default`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, office, options);
  }
  public getDynamicDealTeamByDeal(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/deals/${dealId}/dynamic-teams`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }
  public getDynamicDealTeamByDealAtSpecificRevision(dealId: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/deals/${dealId}/dynamic-teams/revision/${revisionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }
  public saveDynamicDealTeam(dynamicDealTeam: any): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/deals/dynamic-teams`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, dynamicDealTeam, options);
  }

  public getFundTeamParameters(fundId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/fund-team/${fundId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }

  public getDynamicFundTeamById(fundId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-teams/dynamic/${fundId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }
  public getDynamicFundTeamByIdAtSpecificRevision(fundId: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-teams/dynamic/${fundId}/revision/${revisionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }

  public saveDynamicFundTeam(dynamicFundTeam: any): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-teams/dynamic`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, dynamicFundTeam, options);
  }
}
