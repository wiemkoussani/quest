import { ElementRef, Injectable, Renderer2 } from '@angular/core';
import { HttpClient, HttpEvent, HttpRequest } from '@angular/common/http';
import { Observable, Subject } from 'rxjs';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { Deal } from '../models/Deal';
import { Stakeholder } from '../models/stakeholder';

@Injectable({
  providedIn: 'root',
})
export class PipelineService extends BaseHttpService {
  closeWindowNotification: Subject<any> = new Subject();

  constructor(private httpClient: HttpClient) {
    super('');
  }

  public getDealById(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/main-deal-details/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri + id, options);
  }
  public getDealByIdAtSpecificRevision(id: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/main-deal-details/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(`${uri + id}/revision/${revisionId}`, options);
  }

  public getDealInvestmentAndCashflows(fundId: number, companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deals/fund/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(`${uri + fundId}/company/${companyId}`, options);
  }

  public getContactById(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/contacts/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri + id, options);
  }

  downloadFile(fileId): Observable<any> {
    let uri = `${this.baseResourceURI}/files/download/`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.responseType = 'blob';
    return this.httpClient.get<any>(uri + fileId, options);
  }

  getDealShortcutById(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deals/shortcut`;
    let options = { ...this.options };
    let params: any = {};
    params.id = id;

    options.withCredentials = true;
    options.params = params;
    return this.httpClient.get<any>(uri, options);
  }
  getDealShortcutAudit(id: number, revisionNumber: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deals/shortcut/${id}/revision/${revisionNumber}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }
  getDealDetailsById(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-details`;
    let options = { ...this.options };
    let params: any = {};
    params.id = id;

    options.withCredentials = true;
    options.params = params;
    return this.httpClient.get<any>(uri, options);
  }

  getAboutDealParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/deals`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }

  updateDeal(dealDetails): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-details`;
    let options = { ...this.options };
    let params: any = {};
    params.id = dealDetails.id;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post(uri, dealDetails, options);
  }

  uploadFile(file): Observable<HttpEvent<{}>> {
    let uri = `${this.baseResourceURI}/files/upload`;
    // let options = {...this.options};
    // options.withCredentials = true;
    let formdata: FormData = new FormData();

    formdata.append('file', file);
    const req = new HttpRequest('POST', uri, formdata, {
      withCredentials: true,
    });
    return this.httpClient.request(req);
  }

  getWorkflowDetails(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/main-deal-details/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  }

  printDisbursementSheet(ds, dealId): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-export/${dealId}/disbursement-sheet-printer`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.httpClient.post(uri, ds, options);
  }

  downloadDocument(id: number): Observable<Blob> {
    let uri = `${this.baseResourceURI}/files/download/`;
    return this.httpClient.get(uri + id, {
      responseType: 'blob',
      headers: this.options,
      withCredentials: true,
    });
  }

  sendCloseWindowNotification(destination?: string) {
    this.closeWindowNotification.next(destination);
  }

  getCloseWindowNotification() {
    return this.closeWindowNotification.asObservable();
  }

  removeDeal(dealId): Observable<any> {
    let uri = `${this.baseResourceURI}/deals/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.httpClient.delete(uri, options);
  }

  public getDealStakeholders(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/stakeholders/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }
  public getDealStakeholdersAtSpecificRevision(dealId: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/stakeholders/${dealId}/revision/${revisionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public saveDealStakeholders(dealId: number, stakeholder: Stakeholder): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/stakeholders/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, stakeholder, options);
  }

  public deleteStakeholder(stakeholderId: number, dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/stakeholders/${stakeholderId}/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete<Observable<any>>(uri, options);
  }

  public getRelatedDeals(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/related-deals/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getDealListWithSpecifiedFund(): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/fees/specified-fund`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public makeReadOnly(renderer: Renderer2, elRef: ElementRef) {
    let headerElsTagButton = elRef.nativeElement.getElementsByTagName('button');
    let headerElsClass = elRef.nativeElement.getElementsByClassName('form-group');
    let headerElsScroller = elRef.nativeElement.getElementsByClassName('ui-table-scrollable-wrapper');
    let operations = elRef.nativeElement.getElementsByClassName('operation-btn');
    let headerElsTagRadioButton = elRef.nativeElement.getElementsByTagName('p-radiobutton');
    let headerElsTagPcheckbox = elRef.nativeElement.getElementsByTagName('p-checkbox');
    let elsClass = elRef.nativeElement.getElementsByClassName('revision');

    var i;
    for (i = 0; i < headerElsClass.length; i++) {
      renderer.setStyle(headerElsClass[i], 'pointer-events', 'none');
    }
    for (i = 0; i < headerElsTagButton.length; i++) {
      renderer.setStyle(headerElsTagButton[i], 'display', 'none');
    }
    for (i = 0; i < headerElsScroller.length; i++) {
      renderer.setStyle(headerElsScroller[i], 'pointer-events', 'auto');
    }
    for (i = 0; i < headerElsTagRadioButton.length; i++) {
      renderer.setStyle(headerElsTagRadioButton[i], 'pointer-events', 'none');
    }
    for (i = 0; i < headerElsTagPcheckbox.length; i++) {
      renderer.setStyle(headerElsTagRadioButton[i], 'pointer-events', 'none');
    }
    for (i = 0; i < elsClass.length; i++) {
      renderer.setStyle(elsClass[i], 'display', 'none');
    }
    for (i = 0; i < operations.length; i++) {
      renderer.setStyle(operations[i], 'pointer-events', 'none');
    }
  }
}
