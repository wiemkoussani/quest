import { Injectable } from '@angular/core';
import { Observable, BehaviorSubject } from 'rxjs';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { PageQuery } from 'models-lib';
import { ManagementFeesWrapperDto } from '../models/management-fees-wrapper-dto';
import { ManagementFeesConfiguration } from '../models/management-fees-configuration';

@Injectable({
  providedIn: 'root',
})
export class ManagementFeesService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public getShareholdersPage(fundId: number, filteredYears: number[], pageRequested: PageQuery): Observable<any> {
    let uri = `${this.baseResourceURI}/management-fees/funds/${fundId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.itemPerPage = pageRequested.pageSize;
    params.page = pageRequested.pageNumber;
    options.params = params;
    return this.http.post<Observable<any>>(uri, filteredYears, options);
  }

  public saveMangementFeesConfigurations(wrapper: ManagementFeesWrapperDto): Observable<any> {
    let uri = `${this.baseResourceURI}/management-fees/configurations`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, wrapper, options);
  }

  public getMangementFeesConfigurationsByFund(fundId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/management-fees/configurations/${fundId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getStatsPerYear(fundId: number, config: ManagementFeesConfiguration): Observable<any> {
    let uri = `${this.baseResourceURI}/management-fees/funds/${fundId}/stats-per-year`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, config, options);
  }
}
