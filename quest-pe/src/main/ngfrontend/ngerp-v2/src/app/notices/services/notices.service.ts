import { Injectable } from '@angular/core';
import { Observable, noop, BehaviorSubject } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { Notice } from '../models/notice';
import { TableConfig } from '../notices-config';
import { PageQuery } from 'models-lib';
import { isNil } from 'lodash';
import { NoticeFilter } from '../models/notice-filter';
import { NoticeValidation } from '../models/notice-validation';
import { DrawdownSubTypeDistribution } from '../models/drawdown-sub-type-distribution';
import { switchMap, tap } from 'rxjs/operators';
import { saveAs } from 'file-saver';
import { Drawdown } from '../models/drawdown';
import { StatsDto } from '../models/stats-dto';
import { NoticePDFInfoDto } from '../models/notice-pdf-info-dto';
import { TranslateService } from '@ngx-translate/core';
import { AuditsService } from '../../utils/services/audits.service';

@Injectable({
  providedIn: 'root',
})
export class NoticesService extends BaseHttpService {
  filter: BehaviorSubject<NoticeFilter> = new BehaviorSubject<NoticeFilter>(new NoticeFilter());
  isGlobal: boolean = false;
  readOnly: boolean;
  revisionId: number;
  fundId: number;

  drawdownsDistributions: BehaviorSubject<Drawdown[]> = new BehaviorSubject<Drawdown[]>([]);
  noticeDueDate: BehaviorSubject<Date> = new BehaviorSubject<Date>(new Date());

  constructor(
    private httpClient: HttpClient,
    private translate: TranslateService,
    private auditsService: AuditsService,
  ) {
    super('');
  }

  getNoticeTableColumns = () => {
    return TableConfig.getNoticeTableColumns(this.isGlobal, this.translate);
  };

  public loadNoticesPage = (pageRequested: PageQuery): Observable<any> => {
    let currentFilter = this.filter.getValue();
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.itemPerPage = pageRequested.pageSize;
    params.page = pageRequested.pageNumber;
    let uri;
    if (this.readOnly) {
      uri = `${this.baseResourceURI}/notices/page/revision`;
      params.revisionId = this.revisionId;
    } else {
      uri = `${this.baseResourceURI}/notices/page`;
      !isNil(pageRequested.sortField) ? (params.sortField = pageRequested.sortField) : noop();
      if (!isNil(pageRequested.sortOrder)) {
        params.order = pageRequested.sortOrder == 1 ? 'ASC' : 'DESC';
      }
      !isNil(pageRequested.groupByField) ? (params.groupByField = pageRequested.groupByField) : noop();
      !isNil(pageRequested.searchTerm) ? (params.searchTerm = pageRequested.searchTerm) : noop();
    }
    options.params = params;
    return this.httpClient.post<Observable<any>>(uri, currentFilter, options);
  };

  public getAllNotices(filter: NoticeFilter): Observable<any> {
    let uri = `${this.baseResourceURI}/notices/all`;
    let currentFilter = this.filter.getValue();
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, filter, options);
  }
  public getAllNoticesDrawdown(filter: NoticeFilter): Observable<any> {
    let uri = `${this.baseResourceURI}/notices/drawdowns/filter`;
    let currentFilter = this.filter.getValue();
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, filter, options);
  }
  public getParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/loan`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public saveNotice(notice: Notice): Observable<any> {
    let uri = `${this.baseResourceURI}/notices`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, notice, options);
  }

  // public deleteNotice(id: number): Observable<any> {
  //   let uri = `${this.baseResourceURI}/notices/${id}/`;
  //   let options = { ...this.options };
  //   options.withCredentials = true;
  //   return this.httpClient.delete<Observable<any>>(uri, options);
  // }

  public deleteNotice(id: number): Observable<any> {
    const uri = `${this.baseResourceURI}/notices/${id}`;
    const options = { ...this.options, withCredentials: true };

    return this.httpClient.delete<any>(uri, options);
  }

  public checkValidation(dto: NoticeValidation): Observable<any> {
    let uri = `${this.baseResourceURI}/notices/validation`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, dto, options);
  }
  public getInvestorsByFund(fundId: number, infoDto: NoticePDFInfoDto): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/funds/${fundId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, infoDto, options);
  }

  public saveDrawdown(drawdown: any): Observable<any> {
    let uri = `${this.baseResourceURI}/notices/drawdowns`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, drawdown, options);
  }

  public getInvestorCashflowTypes(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/investor-cashflow-types`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public calculateContributions(distribution: DrawdownSubTypeDistribution): Observable<any> {
    let uri = `${this.baseResourceURI}/notices/drawdowns/subtype/contribution`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, distribution, options);
  }

  exportNoticeDetails(filter: NoticeFilter) {
    let uri = `${this.baseResourceURI}/notices/export`;
    let options = { ...this.options };
    let drawdownsDistributions = this.drawdownsDistributions.getValue();
    filter.drawdowns = [...drawdownsDistributions];
    let params: any = {};
    options.params = params;
    options.withCredentials = true;
    this.httpClient
      .post<Observable<any>>(uri, filter, options)
      .pipe(
        switchMap((document: any) => this.downloadDocument(document['id'])),
        tap((document) => {
          const data = new Blob([document], { type: 'application/octet-stream' });
          saveAs(data, 'noticesDetails.xlsx');
        }),
      )
      .subscribe();
  }

  downloadDocument(id: number): Observable<Blob> {
    let uri = `${this.baseResourceURI}/files/download/`;
    return this.httpClient.get(uri + id, {
      responseType: 'blob',
      headers: this.options,
      withCredentials: true,
    });
  }

  public getShareholdingStats(statsDto: StatsDto): Observable<any> {
    let uri = `${this.baseResourceURI}/notices/stats/shareholding`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, statsDto, options);
  }

  public getCumulativeStats(statsDto: StatsDto): Observable<any> {
    let uri = `${this.baseResourceURI}/notices/stats/cumulative`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, statsDto, options);
  }

  public getStats(dto: StatsDto): Observable<any> {
    let uri = `${this.baseResourceURI}/notices/stats`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, dto, options);
  }

  public saveNoticeReportConfig(config: any, fundId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/notices/report-configurations/${fundId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, config, options);
  }

  public getNoticeReportConfigById(fundId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/notices/report-configurations/${fundId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getPDFBreakDownStats(info: NoticePDFInfoDto): Observable<any> {
    let uri = `${this.baseResourceURI}/notices/stats/pdf/aggregate`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, info, options);
  }
  printNoticeDocument(data): Observable<any> {
    let uri = `${this.baseResourceURI}/notices/documents`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.httpClient.post(uri, data, options);
  }

  public getBankAccountByFund(fundId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/notices/bank-account/${fundId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  removeDrawdownSubType(id): Observable<any> {
    let uri = `${this.baseResourceURI}/notices/drawdowns/subtype/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.httpClient.delete(uri, options);
  }

  removeDrawdown(id): Observable<any> {
    let uri = `${this.baseResourceURI}/notices/drawdowns/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.httpClient.delete(uri, options);
  }

  public getDrawdownsByNoticeId(noticeId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/notices/drawdowns/${noticeId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }
}
