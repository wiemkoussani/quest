import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ComplianceChecklist } from '../models/compliance-checklist';

@Injectable({
  providedIn: 'root',
})
export class ChecklistsService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  getDealCheckLists(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deals/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + dealId}/checklists`, options);
  }

  getComplianceChecklist(checklistId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/checklists/compliance/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + checklistId, options);
  }

  getChecklistParameters(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/checklists/parameters/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  getCheckListParametersByRequestId(reqId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/checklists/request/parameters/${reqId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  saveComplianceChecklist(dealId, entity: ComplianceChecklist): Observable<any> {
    let uri = `${this.baseResourceURI}/process/checklists/compliance/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, entity, options);
  }

  getSigningChecklist(checklistId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/checklists/signing/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + checklistId, options);
  }
  saveSigningChecklist(dealId, entity: any): Observable<any> {
    let uri = `${this.baseResourceURI}/process/checklists/signing/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, entity, options);
  }

  getDisbursementCheckList(checklistId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/checklists/disbursement/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + checklistId, options);
  }
  saveDisbursementCheckList(dealId, entity: any): Observable<any> {
    let uri = `${this.baseResourceURI}/process/checklists/disbursement/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, entity, options);
  }
  getExitCheckList(checklistId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/checklists/exit/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + checklistId, options);
  }
  saveExitCheckList(dealId, entity: any): Observable<any> {
    let uri = `${this.baseResourceURI}/process/checklists/exit/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, entity, options);
  }
}
