import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient, HttpHeaders, HttpRequest } from '@angular/common/http';
import { BehaviorSubject, noop, Observable } from 'rxjs';
import { CapitalCallAndDistribution } from '../models/capital-calls-distribution';
import { CapitalCallsFilter } from '../models/capital-calls-dist-filter';
import { isNil } from 'lodash';
import { FundName, PageQuery } from 'models-lib';
import { TranslateService } from '@ngx-translate/core';
import { AuditsService } from '../../utils/services/audits.service';

@Injectable({
  providedIn: 'root',
})
export class CapitalCallsAndDistributionsService extends BaseHttpService {
  filter: BehaviorSubject<CapitalCallsFilter> = new BehaviorSubject<CapitalCallsFilter>(new CapitalCallsFilter());
  fund: FundName;
  readOnly;
  revisionId;

  constructor(private http: HttpClient, private translate: TranslateService, private auditsService: AuditsService) {
    super('');
  }

  public getCapitalCallsAndDistPage = (requestedPage: PageQuery): Observable<any> => {
    let uri;
    let options = { ...this.options };
    options.withCredentials = true;
    let currentFilter = this.filter.getValue();
    let params: any = {};
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    if (this.readOnly) {
      uri = `${this.baseResourceURI}/capital-calls-and-dists/page/revision`;
      params.revisionId = this.revisionId;
    } else {
      uri = `${this.baseResourceURI}/capital-calls-and-dists/page`;
      !isNil(requestedPage.sortField) ? (params.sortField = requestedPage.sortField) : noop();
      if (!isNil(requestedPage.sortOrder)) {
        params.order = requestedPage.sortOrder == 1 ? 'ASC' : 'DESC';
      }
      !isNil(requestedPage.groupByField) ? (params.groupByField = requestedPage.groupByField) : noop();
      !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();
    }
    options.params = params;
    return this.http.post<Observable<any>>(uri, currentFilter, options);
  };

  public getParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/capital-calls-and-dists`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public saveCapitalCall(capitalCall: CapitalCallAndDistribution): Observable<any> {
    let uri = `${this.baseResourceURI}/capital-calls-and-dists`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, capitalCall, options);
  }

  public deleteCapitalCall(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/capital-calls-and-dists/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete<Observable<any>>(uri + id, options);
  }

  public importFile(file: any): Observable<any> {
    let uri = `${this.baseResourceURI}/capital-calls-and-dists/import`;
    let formData: FormData = new FormData();
    formData.append('file', file, file.name);
    const req = new HttpRequest('POST', uri, formData, {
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
  public convertAmountToFundCcyAmount(capitalCall: CapitalCallAndDistribution): Observable<any> {
    let uri = `${this.baseResourceURI}/capital-calls-and-dists/convert/amount`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, capitalCall, options);
  }
  public convertFundCcyAmountToAmount(capitalCall: CapitalCallAndDistribution): Observable<any> {
    let uri = `${this.baseResourceURI}/capital-calls-and-dists/convert-Fccy/amount`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, capitalCall, options);
  }

  public getCapitalCallAndDistsGptAnalysis(fundId: number): Observable<any> {
    let uri = this.baseResourceURI + '/capital-calls-and-dists/gpt-insight/';
    const options = {
      headers: new HttpHeaders({
          'Content-Type': 'application/json',
      }),
      withCredentials: true,
      responseType: 'text' as 'json'
  };
    return this.http.get<Observable<any>>(uri + fundId, options);
  }
}

