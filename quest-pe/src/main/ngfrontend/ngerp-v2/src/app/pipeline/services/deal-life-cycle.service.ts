import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class DealLifeCycleService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  submitStatusModificationRequest(dealId, requestedStatus?, reasonOfRejection?): Observable<any> {
    let uri = `${this.baseResourceURI}/process/status/modification-requests/${dealId}`;
    let options = { ...this.options };
    let params = new HttpParams();
    if (requestedStatus != null) params = params.append('requestedStatus', requestedStatus);
    if (reasonOfRejection != null) params = params.append('reasonOfRejection', reasonOfRejection);
    options.params = params;
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, {}, options);
  }

  goToOnHoldStatus(dealId, reasonOfRejection?, teams?): Observable<any> {
    let uri = `${this.baseResourceURI}/process/status/pause-current/${dealId}`;
    let options = { ...this.options };
    let params = new HttpParams();
    if (reasonOfRejection != null) params = params.append('reasonOfRejection', reasonOfRejection);
    options.params = params;
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, teams, options);
  }

  goToDeadStatus(dealId, reasonOfRejection, teams): Observable<any> {
    let uri = `${this.baseResourceURI}/process/status/dead-current/${dealId}`;
    let options = { ...this.options };
    let params = new HttpParams();
    params = params.append('reasonOfRejection', reasonOfRejection);
    options.params = params;
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, teams, options);
  }

  exitFromOnHoldStatus(dealId): Observable<any> {
    let uri = `${this.baseResourceURI}/process/go-back-to-current/${dealId}`;
    let options = { ...this.options };
    let params = new HttpParams();
    options.params = params;
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, {}, options);
  }

  exitFromDeadStatus(dealId): Observable<any> {
    let uri = `${this.baseResourceURI}/process/status/exit-dead/${dealId}`;
    let options = { ...this.options };
    let params = new HttpParams();
    options.params = params;
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, {}, options);
  }

  checkDealFundNeed(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/status/deal-fund-need/check`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri, dealId, options);
  }
}
