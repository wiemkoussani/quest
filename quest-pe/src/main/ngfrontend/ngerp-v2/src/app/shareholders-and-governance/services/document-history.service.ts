import { Injectable } from '@angular/core';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class DocumentHistoryService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  getShareholderDocuments(companyId: Number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies-shareholding/shareholders/documents/${companyId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  saveShareholderDocument(docDto: any, companyId: Number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies-shareholding/shareholders/documents/${companyId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, docDto, options);
  }

  getAffiliateDocuments(companyId: Number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies-shareholding/affiliates/documents/${companyId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  saveAffiliateDocument(docDto: any, companyId: Number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies-shareholding/affiliates/documents/${companyId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, docDto, options);
  }

  downloadFile(fileId): Observable<any> {
    let uri = `${this.baseResourceURI}/files/download/`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.responseType = 'blob';
    return this.http.get<any>(uri + fileId, options);
  }

  removeDocumentById(documentId: Number): Observable<any> {
    let uri = `${this.baseResourceURI}/edm/documents/${documentId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete<Observable<any>>(uri, options);
  }
}
