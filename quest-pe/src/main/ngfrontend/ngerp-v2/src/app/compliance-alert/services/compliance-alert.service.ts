import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs/internal/Observable';
import { PageQuery } from 'models-lib';
import { ResultWrapper } from 'src/app/utils/models/result-wrapper.model';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { ComplianceAlert } from '../models/compliance-alert';

@Injectable({
  providedIn: 'root',
})
export class ComplianceAlertService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }
  public activateAlert(alertId, activate: boolean) {
    let uri = `${this.baseResourceURI}/compliance-alerts/activate/`;
    return this.http.put<any>(uri + alertId, activate);
  }

  public saveAlert(alert: ComplianceAlert) {
    let uri = `${this.baseResourceURI}/compliance-alerts`;
    console.log(alert);
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<ComplianceAlert>>(uri, alert, options);
  }

  public loadAlerts = (
    pageRequested: PageQuery,
    scope: string = null,
    monitoringTargets: number[] = [],
  ): Observable<any> => {
    let uri = `${this.baseResourceURI}/compliance-alerts/page`;
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = pageRequested.pageSize;
    params.page = pageRequested.pageNumber;
    params.order = 'DESC';
    if (scope != null) {
      params.scope = scope;
    }
    params.monitoringTargets = monitoringTargets;
    //monitoringTargets.forEach((target) => params.append('monitoringTargets', target));
    options.params = params;
    options.withCredentials = true;
    return this.http.get<ResultWrapper<any>>(uri, options);
  };

  public removeAlert(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/compliance-alerts/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete(uri + id, options);
  }
}
