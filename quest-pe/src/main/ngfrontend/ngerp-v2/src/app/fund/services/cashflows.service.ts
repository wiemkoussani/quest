import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpEvent, HttpRequest } from '@angular/common/http';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { Observable } from 'rxjs';
import { CashflowFilter } from '../models/cashflow-filter';
import { Cashflow } from '../models/cashflow';

@Injectable({
  providedIn: 'root',
})
export class CashflowsService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public getCashflowsPageByFund(id: number, page: number, itemPerPage: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/funds/`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (page != null) {
      params.page = page;
    }
    if (itemPerPage != null) {
      params.itemPerPage = itemPerPage;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri + id, options);
  }
  public getCashflowsPage(page: number, itemPerPage: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows`;
    let options = { ...this.options };
    let params: any = {};
    if (itemPerPage != null) {
      params.itemPerPage = itemPerPage;
    }
    if (page != null) {
      params.page = page;
    }
    options.params = params;
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/fund-cashflows`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getPortfolioCompaniesSearchResults(word: string): Observable<any> {
    let uri = `${this.baseResourceURI}/africinvest-entities/in-portfolio-companies`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }
  public getFilterCompaniesSearchResults(word: string): Observable<any> {
    let uri = `${this.baseResourceURI}/africinvest-entities/companies`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }
  public getFilterFundSearchResults(word: string): Observable<any> {
    let uri = `${this.baseResourceURI}/africinvest-entities/funds`;
    let options = { ...this.options };
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    options.withCredentials = true;
    return this.http.get(uri, options);
  }

  public checkCompanyFundExistence(fundId: number, companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/funds/validation/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + fundId}/companies/${companyId}`, options);
  }

  public saveCashflow(cashflow: Cashflow): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, cashflow, options);
  }

  public getFundCashflow(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + id, options);
  }

  public deleteCashflow(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete<Observable<any>>(uri + id, options);
  }

  public getCompaniesSearchResults(word: string): Observable<any> {
    let uri = `${this.baseResourceURI}/africinvest-entities/companies`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getFilteredCashflowsPage(filter: CashflowFilter, page: number, itemPerPage: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/filter`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (page != null) {
      params.page = page;
    }
    if (itemPerPage != null) {
      params.itemPerPage = itemPerPage;
    }
    options.params = params;
    return this.http.post<Observable<any>>(uri, filter, options);
  }

  public importFile(file: any): Observable<any> {
    let uri = `${this.baseResourceURI}/import/fund-cashflows`;
    let headersObj = new HttpHeaders({});
    headersObj = headersObj.set('Accept', 'application/json');
    headersObj = headersObj.set('Authorization', this.options.headers.get('Authorization'));
    let optionsObj = { headers: headersObj };
    let formData: FormData = new FormData();
    formData.append('file', file, file.name);
    return this.http.post<Observable<any>>(uri, formData, optionsObj);
  }

  uploadFile(file): Observable<HttpEvent<{}>> {
    let uri = `${this.baseResourceURI}/files/upload`;
    let formdata: FormData = new FormData();
    formdata.append('file', file);
    const req = new HttpRequest('POST', uri, formdata, {
      withCredentials: true,
    });
    return this.http.request(req);
  }

  downloadFile(fileId): Observable<any> {
    let uri = `${this.baseResourceURI}/files/download/`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.responseType = 'blob';
    return this.http.get<any>(uri + fileId, options);
  }

  public exportAllCashflows() {
    let uri = `${this.baseResourceURI}/fund-cashflows/export/all`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, null, options);
  }

  public exportFilteredCashflows(filter: any) {
    let uri = `${this.baseResourceURI}/fund-cashflows/export/filter`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, filter, options);
  }
}
