import { BaseHttpService } from '../../utils/services/base-http.service';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';

@Injectable({
  providedIn: 'root',
})
export class WorkflowService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public getLastUsedCustomWorkflow(): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/custom-workflows/last`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getLastCompanyStatusDefinitionByCustomWorkflow(customWorkflowId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/custom-workflows/${customWorkflowId}/company-status-configuration/last`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getCustomWorkflowByCompanyProfile(companyId): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/custom-workflows/companies/${companyId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
}
