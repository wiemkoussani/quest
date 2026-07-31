import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { CoInvestor } from '../models/coinvestor';
import { isNil } from 'lodash';

@Injectable({
  providedIn: 'root',
})
export class CoInvestorService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
    super('');
  }
  public getcoInvestorParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/co-investors`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }
  /** get coinvestors */
  public getCoInvestors(data: any, revisionId: number): Observable<any> {
    if (!isNil(data.deal)) {
      if (isNil(revisionId)) {
        return this.getDealCoInvestors(data.deal.id);
      }
      return this.getDealCoInvestorsAtSpecificRevision(data.deal.id, revisionId);
    }

    return this.getCompanyCoInvestors(data.company.id, revisionId);
  }

  public getDealCoInvestors(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/co-investors/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }
  public getDealCoInvestorsAtSpecificRevision(id: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/co-investors/${id}/revision/${revisionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }
  public getCompanyCoInvestors(id: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/co-investors/${id}/revision/${revisionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }
  /** */

  /** save coinvestor */
  public saveCoinvestor(data: any, coinvestor: CoInvestor): Observable<any> {
    if (!isNil(data.deal)) return this.saveDealCoinvestor(data.deal.id, coinvestor);
    return this.saveCompanyCoinvestor(data.company.id, coinvestor);
  }

  public saveDealCoinvestor(id: number, coinvestor: CoInvestor): Observable<any> {
    let uri = `${this.baseResourceURI}/co-investors/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, coinvestor, options);
  }
  public saveCompanyCoinvestor(id: number, coinvestor: CoInvestor): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/co-investors/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, coinvestor, options);
  }
  /**  **/

  public deleteCoinvestor(id: number): Observable<{}> {
    let uri = `${this.baseResourceURI}/co-investors`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete(`${uri}/${id}`, options);
  }

  getDeletedCoInvestors(id: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/co-investors/${id}/${revisionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }
}
