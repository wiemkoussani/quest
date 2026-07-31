import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { BaseHttpService } from '../../shared/services/base-http.service';
import { CapitalCallsFilter } from 'src/app/fund/models/capital-calls-dist-filter';

@Injectable()
export class CapcallanddestributionsService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public getCapitalCallAndDistByFundId(id: number, page: number, itemPerPage): Observable<any> {
    let uri = `${this.baseResourceURI}/capital-calls-and-dists/inv-portal/fundId/`;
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

  public getParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/capital-calls-and-dists`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public searchInvestors(word: string): Observable<any> {
    let uri = `${this.baseResourceURI}/africinvestEntity/investors`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getFilteredCapitalCallsAndDistPage(
    filter: CapitalCallsFilter,
    searchTerm: string,
    page: number,
    itemPerPage: number,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/capital-calls-and-dists/filter`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (page != null) {
      params.page = page;
    }
    if (itemPerPage != null) {
      params.itemsPerPage = itemPerPage;
    }
    params.searchTerm = searchTerm;
    options.params = params;
    return this.http.post<Observable<any>>(uri, filter, options);
  }

  public exportFilteredCapitalCallAndDists(filter: any, searchTerm: string) {
    let uri = `${this.baseResourceURI}/capital-calls-and-dists/export/filter`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.searchTerm = searchTerm;
    options.params = params;
    return this.http.post(uri, filter, options);
  }

  downloadFile(fileId): Observable<any> {
    let uri = `${this.baseResourceURI}/files/download/`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.responseType = 'blob';
    return this.http.get<any>(uri + fileId, options);
  }

  public getOverviewChartDataByFundId(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/capital-calls-and-dists/inv-portal/chart-data/funds/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
}
