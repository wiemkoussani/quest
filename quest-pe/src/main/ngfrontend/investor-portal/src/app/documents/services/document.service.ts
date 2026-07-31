import { Injectable } from '@angular/core';
import { BaseHttpService } from 'src/app/shared/services/base-http.service';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { DocumentsFilter } from '../models/documentsFilter';

@Injectable({
  providedIn: 'root',
})
export class DocumentService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public downloadZipFile(documentIds: number[]): Observable<any> {
    let uri = `${this.baseResourceURI}/edm/inv-portal/documents/download`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.responseType = 'blob';
    return this.http.post<Observable<any>>(uri, documentIds, options);
  }

  public getFoldersTree(): Observable<any> {
    let uri = `${this.baseResourceURI}/edm/inv-portal/categories`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getFundDocuments(page: number = null, filters: DocumentsFilter): Observable<any> {
    let uri = `${this.baseResourceURI}/edm/inv-portal/documents/filter`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (page != null) {
      params.page = page;
    }
    if (filters != null) {
      params.body = filters;
    }
    params.itemPerPage = 10;
    options.params = params;
    return this.http.post<Observable<any>>(uri, filters, options);
  }

  public getInvestorFunds(): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/inv-portal`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getFundDocumentsList(filters: DocumentsFilter): Observable<any> {
    let uri = `${this.baseResourceURI}/edm/inv-portal/documents/global-filter`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (filters != null) {
      params.body = filters;
    }
    options.params = params;
    return this.http.post<Observable<any>>(uri, filters, options);
  }
}
