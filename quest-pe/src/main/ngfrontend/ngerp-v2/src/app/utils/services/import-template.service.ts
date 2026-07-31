import { Injectable } from '@angular/core';
import { BaseHttpService } from './base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { NoticeTemplateImportConfiguration } from 'src/app/notices/models/notice-template-import-configuration';

@Injectable({
  providedIn: 'root',
})
export class ImportTemplateService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
    super('');
  }
  downloadFile(fileId): Observable<any> {
    let uri = `${this.baseResourceURI}/files/download/`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.responseType = 'blob';
    return this.httpClient.get<any>(uri + fileId, options);
  }

  public exportTemplate(typeURI: string): Observable<any> {
    let uri = `${this.baseResourceURI}/import/${typeURI}/templates/generate`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, null, options);
  }

  public exportLoanTemplate(isPortfolioLoan: boolean): Observable<any> {
    let uri = `${this.baseResourceURI}/import/loans/`;
    uri += `${isPortfolioLoan ? 'portfolio' : 'investor'}/templates/generate`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, null, options);
  }

  public exportNoticeTemplate(data: NoticeTemplateImportConfiguration): Observable<any> {
    let uri = `${this.baseResourceURI}/import/notices/templates/generate`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, data, options);
  }

  public exportNoticeTemplateOld(data: NoticeTemplateImportConfiguration): Observable<any> {
    let uri = `${this.baseResourceURI}/notices/import/templates/generate`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, data, options);
  }

  public exportDealAndCompanyTemplate(): Observable<any> {
    let uri = `${this.baseResourceURI}/companies-and-deals/generate-import-template`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, null, options);
  }

  public exportFinancialTemplate(type: string): Observable<any> {
    let uri = `${this.baseResourceURI}/financials/templates/import`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.financialSector = type;
    options.params = params;
    return this.httpClient.post(uri, null, options);
  }

  public exportImpactTemplate(type: string): Observable<any> {
    let uri = `${this.baseResourceURI}/impacts/templates/import`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.financialSector = type;
    options.params = params;
    return this.httpClient.post(uri, null, options);
  }
}
