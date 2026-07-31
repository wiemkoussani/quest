import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ChecklistInstance } from '../models/ChecklistInstance';
import { ChecklistData } from '../models/ChecklistData';

@Injectable({
  providedIn: 'root',
})
export class CustomChecklistService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }
  public saveCustomChecklist(customChecklist): Observable<any> {
    let uri = `${this.baseResourceURI}/checklist-builder/checklists`;
    let options = { ...this.options };
    options.withCredentials = true;
    customChecklist.active = true;
    return this.http.post<Observable<any>>(uri, customChecklist, options);
  }

  public getCustomChecklists(
    page: number = null,
    itemsPerPage: number = null,
    searchQuery: string = null,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/checklist-builder/checklists`;
    let options = { ...this.options };
    let params: any = {};
    if (itemsPerPage != null) {
      params.itemPerPage = itemsPerPage;
    }
    if (page != null) {
      params.page = page;
    }
    if (searchQuery != null) {
      params.search = searchQuery;
    }
    options.params = params;
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public saveChecklistInstance(customChecklistId, checklistInstance: ChecklistInstance) {
    let uri = `${this.baseResourceURI}/checklist-instances`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, checklistInstance, options);
  }
  public getLastInstance(customChecklistId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/checklist-instances/schemas/${customChecklistId}/last`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  public saveChecklistData(checklistdata: ChecklistData) {
    let uri = `${this.baseResourceURI}/checklist-data`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, checklistdata, options);
  }
  public deleteCustomChecklist(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/checklist-builder/checklists/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete<any>(uri, options);
  }
  public getChecklistDataByWorkflowInstanceAndChecklistInstance(
    workflowInstanceId: number,
    checklistInstanceId: number,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/checklist-data/workflow-instances/${workflowInstanceId}/checklist-instances/${checklistInstanceId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  public getChecklistInstanceListByWorkflowInstance(workflowInstanceId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/checklist-instances/workflow-instances/${workflowInstanceId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  getChecklistParameters(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/status/checklists/parameters/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  public saveChecklist(checklistdata: ChecklistData) {
    let uri = `${this.baseResourceURI}/checklist-data`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, checklistdata, options);
  }

  public checklistDataValidation(checklistdata: ChecklistData) {
    let uri = `${this.baseResourceURI}/checklist-builder/checklists/validate`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, checklistdata, options);
  }

  getChecklistInstanceByChecklistMetaDataId(id): Observable<any> {
    let uri = `${this.baseResourceURI}/checklist-builder/checklists/custom-checklists/${id}/instance/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<ChecklistInstance>>(uri, options);
  }

  cloneChecklistInstance(id): Observable<any> {
    let uri = `${this.baseResourceURI}/checklist-builder/checklists/custom-checklists/${id}/instance/clone`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<ChecklistInstance>>(uri, options);
  }
}
