import { Injectable } from '@angular/core';
import { HttpClient, HttpEvent, HttpRequest } from '@angular/common/http';
import { Observable } from 'rxjs';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { ExitOutlook } from '../models/exit-outlook';
import { ExitTerm } from '../models/exit-term';
@Injectable({
  providedIn: 'root',
})
export class ExitService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
    super('');
  }
  public getDealExitTypes(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/deal-exit-types`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }
  public getExitOutlook(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-exit/${id}/exit-outlook`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }
  public getExitOutlookAtSpecificRevision(id: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-exit/${id}/exit-outlook/revision/${revisionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }
  public getExitTerm(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-exit/${id}/exit-term`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }
  public exitTermParameter(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/deal-exit-term`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }
  public postExitOutlook(id: number, exitOutlook: ExitOutlook): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-exit/${id}/exit-outlook`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, exitOutlook, options);
  }

  public postExitTerm(id: number, exitTerm: ExitTerm): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-exit/${id}/exit-term`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, exitTerm, options);
  }
  uploadFile(file): Observable<HttpEvent<{}>> {
    let uri = `${this.baseResourceURI}/files/upload`;
    let formdata: FormData = new FormData();

    formdata.append('file', file);
    const req = new HttpRequest('POST', uri, formdata, {
      withCredentials: true,
    });
    return this.httpClient.request(req);
  }

  downloadFile(fileId): Observable<any> {
    let uri = `${this.baseResourceURI}/files/download/`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.responseType = 'blob';
    return this.httpClient.get<any>(uri + fileId, options);
  }
}
