import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { isNil } from 'lodash';
import { Shareholder } from '../models/shareholder';
import { CompanyShareholders } from '../models/company-shareholders';

@Injectable({
  providedIn: 'root',
})
export class ShareholderService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  getDealShareholders(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies-shareholding/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + dealId, options);
  }
  getDealShareholdersAtSpecificRevision(dealId: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies-shareholding/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + dealId}/revision/${revisionId}`, options);
  }
  getShareholders(data: any, revisionId: number): Observable<any> {
    console.log(revisionId);
    if (isNil(revisionId)) {
      if (!isNil(data.deal)) return this.getDealShareholders(data.deal.id);
      if (!isNil(data.company)) return this.getCompanyShareholders(data.company.id);
      if (!isNil(data.spv)) return this.getSpvShareholders(data.spv.id);
    } else {
      if (!isNil(data.deal)) return this.getDealShareholdersAtSpecificRevision(data.deal.id, revisionId);
    }
  }

  getShareholdingStats(data: any, revisionId: number): Observable<any> {
    console.log(data);
    console.log(revisionId);
    if (isNil(revisionId)) {
      if (!isNil(data.deal)) return this.getDealShareholdingStats(data.deal.id);
      if (!isNil(data.company)) return this.getCompanyShareholdingStats(data.company.id);
      if (!isNil(data.spv)) return this.getSpvShareholdingStats(data.spv.id);
    } else {
      if (!isNil(data.deal))
        return this.getDealShareholdingStatsAtSpecificRevision(data.deal.id, revisionId);
    }
  }

  getDealShareholdingStats(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies-shareholding/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + dealId}/stats`, options);
  }
  getDealShareholdingStatsAtSpecificRevision(dealId: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies-shareholding/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + dealId}/stats/revision/${revisionId}`, options);
  }
  saveShareholdingStats(data: any, entity: any): Observable<any> {
    if (!isNil(data.deal)) return this.saveDealShareholdingStats(data.deal.company.id, entity);
    if (!isNil(data.spv)) return this.saveSpvShareholdingStats(data.spv.id, entity);
  }
  saveDealShareholdingStats(companyId: number, entity: any): Observable<any> {
    let uri = `${this.baseResourceURI}/companies-shareholding/stats/${companyId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, entity, options);
  }
  saveShareholder(data: any, shareholder: CompanyShareholders): Observable<any> {
    if (!isNil(data.deal)) return this.saveShareholderByDeal(data.deal.id, shareholder);
    if (!isNil(data.company)) return this.saveShareholderByCompany(data.company.id, shareholder);
    if (!isNil(data.spv)) return this.saveShareholderBySpv(data.spv.id, shareholder);
  }
  saveShareholderByDeal(dealId: number, entity: any): Observable<any> {
    let uri = `${this.baseResourceURI}/companies-shareholding/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, entity, options);
  }

  getCompanyShareholders(companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies-shareholding/shareholders/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + companyId, options);
  }

  getCompanyShareholdingStats(companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies-shareholding/stats/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + companyId, options);
  }

  saveShareholderByCompany(companyId: number, entity: any): Observable<any> {
    let uri = `${this.baseResourceURI}/companies-shareholding/shareholders/${companyId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, entity, options);
  }
  saveShareholderBySpv(spvId: number, entity: any): Observable<any> {
    let uri = `${this.baseResourceURI}/spv/${spvId}/shareholder`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, entity, options);
  }

  public getShareholderParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/shareholder`;
    let options = { ...this.options };
    let params: any = {};
    options.params = params;
    options.withCredentials = true;
    return this.http.get(uri, options);
  }

  public removeDealShareholder(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies-shareholding/${id}`;
    let options = { ...this.options };
    let params: any = {};
    if (id != null) {
      params.shareholdingId = id;
    }
    options.params = params;
    options.withCredentials = true;
    return this.http.delete(uri, options);
  }
  getSpvShareholders(spvId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/spv/${spvId}/shareholder`;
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

  saveSpvShareholdingStats(spvId: number, entity: any): Observable<any> {
    let uri = `${this.baseResourceURI}/spv/shareholding-stats/${spvId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, entity, options);
  }
  public removeShareholder(data: any, id: number): Observable<any> {
    if (isNil(data.spv)) {
      return this.removeDealShareholder(id);
    }
    return this.removeSpvShareholder(id);
  }
  public removeSpvShareholder(id: number): Observable<any> {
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

  public exportShareholding(dealId: number) {
    let uri = `${this.baseResourceURI}/companies-shareholding/${dealId}/export`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, options);
  }
  downloadFile(fileId): Observable<any> {
    let uri = `${this.baseResourceURI}/files/download/`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.responseType = 'blob';
    return this.http.get<any>(uri + fileId, options);
  }
}
