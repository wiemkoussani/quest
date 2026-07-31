import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient, HttpEvent, HttpRequest } from '@angular/common/http';
import { noop, Observable } from 'rxjs';
import { Financial } from '../models/financial';
import { PageQuery } from 'models-lib';
import { isNil } from 'lodash';

@Injectable({
  providedIn: 'root',
})
export class SpvService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  getSpvLists(itemPerPage: number, page: number): Observable<any> {
    let uri = `${this.baseResourceURI}/spv`;
    let options = { ...this.options };
    let params: any = {};

    if (itemPerPage !== null) {
      params.itemPerPage = itemPerPage;
    }
    if (page !== null) {
      params.page = page;
    }

    options.params = params;
    options.withCredentials = true;
    return this.http.get<any[]>(uri, options);
  }

  getSpvShareholders(spvId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/spv/shareholders/${spvId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  getSpvShareholdingStats(spvId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/spv/shareholding-stats/${spvId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  saveShareholder(spvId: number, entity: any): Observable<any> {
    let uri = `${this.baseResourceURI}/spv/shareholders/${spvId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, entity, options);
  }

  saveShareholdingStats(spvId: number, entity: any): Observable<any> {
    let uri = `${this.baseResourceURI}/spv/shareholding-stats/${spvId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, entity, options);
  }

  public removeShareholder(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/spv/shareholding/${id}`;
    let options = { ...this.options };
    let params: any = {};
    if (id != null) {
      params.shareholdingId = id;
    }
    options.params = params;
    options.withCredentials = true;
    return this.http.delete(uri, options);
  }

  getExitStarteds(itemPerPage: number, page: number): Observable<any> {
    let uri = `${this.baseResourceURI}/portfolios/exit-started-page?itemPerPage=${itemPerPage}&page=${page}`;
    let options = { ...this.options };
    let params: any = {};

    if (itemPerPage !== null) {
      params.itemPerPage = itemPerPage;
    }
    if (page !== null) {
      params.page = page;
    }

    options.params = params;
    options.withCredentials = true;
    return this.http.get<any[]>(uri, options);
  }

  getParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/spv`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  saveSvp(newSvp: any): Observable<any> {
    let uri = `${this.baseResourceURI}/spv`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, newSvp, options);
  }

  saveBankAccount(newBanAcc: any): Observable<any> {
    let uri = `${this.baseResourceURI}/spv/bank-accounts`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, newBanAcc, options);
  }

  editBankAccount(banAcc: any) {
    let obj: any = {};
    obj.accountNumber = banAcc.accountNumber;
    obj.adress = banAcc.adress;
    obj.beneficiaryBank = banAcc.beneficiaryBank;
    obj.beneficiaryName = banAcc.beneficiaryName;
    obj.codeSWIFT = banAcc.codeSWIFT;
    alert(JSON.stringify(obj));
    let uri = `${this.baseResourceURI}/spv/bank-accounts`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, obj, options);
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
    return this.http.request(req);
  }

  downloadFile(fileId): Observable<any> {
    let uri = `${this.baseResourceURI}/files/download/`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.responseType = 'blob';
    return this.http.get<any>(uri + fileId, options);
  }

  removeBankAccount(bankAccountId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/spv/bank-accounts/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete(uri + bankAccountId, options);
  }

  public getSvpDetails(id: string): Observable<any> {
    let uri = `${this.baseResourceURI}/spv/details/`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (id != null) {
      params.id = id;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }

  getSpvFinancials(spvId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/spv/financials/page/${spvId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  getSpvFinancialsAtSpecificRevision(spvId: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/spv/financials/${spvId}/revision/${revisionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  getDeletedSpvFinancials(spvId: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/spv/financials/${spvId}/${revisionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  getSpvFinancial(financialId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/spv/financials/${financialId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  saveSpvFinancial(spvId: number, fn: Financial) {
    let uri = `${this.baseResourceURI}/spv/financials/${spvId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, fn, options);
  }

  public removeFinancial(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/spv/financials/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete(uri, options);
  }

  public removeSpv = (id: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/spv/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete(uri + id, options);
  };

  public verifieSpvDealExistence = (id: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/spv/check-entity-joints/`;
    let options = { ...this.options };
    let params: any = {};
    if (id != null) {
      params.id = id;
    }
    options.params = params;
    options.withCredentials = true;
    return this.http.get(uri + id, options);
  };

  loadSpvPage = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/spv/page`;
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    !isNil(requestedPage.sortField) ? (params.sortField = requestedPage.sortField) : noop();
    if (!isNil(requestedPage.sortOrder)) {
      params.order = requestedPage.sortOrder == 1 ? 'ASC' : 'DESC';
    }
    !isNil(requestedPage.groupByField) ? (params.groupByField = requestedPage.groupByField) : noop();
    !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();
    options.params = params;
    options.withCredentials = true;
    return this.http.get<any[]>(uri, options);
  };

  checkSpvLegalNameExistence(shortName: string): Observable<any> {
    let uri = `${this.baseResourceURI}/spv/check/legal-name-existence`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri, shortName, options);
  }

  checkSpvShortNameExistence(shortName: string): Observable<any> {
    let uri = `${this.baseResourceURI}/spv/check/shortname-existence`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri, shortName, options);
  }
}
