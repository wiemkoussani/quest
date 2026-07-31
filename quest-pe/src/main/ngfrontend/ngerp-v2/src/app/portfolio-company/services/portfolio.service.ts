import { Injectable } from '@angular/core';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { BehaviorSubject, noop, Observable } from 'rxjs';
import { HttpClient, HttpRequest } from '@angular/common/http';
import { ComponentIdentifierForVisibilityEnum, Contact, PageQuery, PortfolioFilter } from 'models-lib';
import { isNil } from 'lodash';
import { TableConfig } from '../portfolio-company.config';
import { concatMap, switchMap } from 'rxjs/operators';
import { saveAs } from 'file-saver';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { PortfolioHistoryUpdate } from '../models/portfolio-history-update';
import { TableColumnEditorBackendService } from '../../table/services/table-column-editor-backend.service';
import { TableDirective } from 'utils-lib';
import { ExportBackendService } from '../../utils/services/export/export.backend.service';

@Injectable()
export class PortfolioService extends BaseHttpService {
  date: number = null;
  isRealizedVisible: boolean = true;
  isUnrealizedVisible: boolean = true;
  isInvDevIndicator: boolean = false;
  filter: BehaviorSubject<PortfolioFilter> = new BehaviorSubject<PortfolioFilter>(new PortfolioFilter());
  fundRelated: boolean;
  currency: string = 'fcy';
  displayedFollowOn: string = 'false';
  portfolioType: string = 'all';

  constructor(
    private http: HttpClient,
    private exportBackendService: ExportBackendService,
    private toggleService: FeatureToggleService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
  ) {
    super('');
  }

  setFields(data) {
    this.fundRelated = data.fundRelated;
  }

  getTableColumns = () => {
    let tableColumns = TableConfig.getPortfolioTableColumns(this.toggleService);
    return this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.PORTFOLIO,
      tableColumns,
    );
  };

  savePortfolioHistory(history: PortfolioHistoryUpdate): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/portfolios/history`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any[]>(uri, history, options);
  }

  getPortfolioHistory(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/portfolios/history/${dealId}`;
    let options = { ...this.options };
    let params: any = {};
    params.dealId = dealId;
    options.params = params;
    options.withCredentials = true;
    return this.http.get<any[]>(uri, options);
  }

  getPortfolioSimulationHistory(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/portfolios/history/performance`;
    let options = { ...this.options };
    let params: any = {};
    params.dealId = dealId;
    options.params = params;
    options.withCredentials = true;
    return this.http.get<any[]>(uri, options);
  }

  removeHistory(performanceSimulationHistoryId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/portfolio/history/simulation/${performanceSimulationHistoryId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete(uri, options);
  }

  evaluatePerformanceHistory(dealId: number, calculationDate: Date): Observable<any> {
    console.log('dealId==>', dealId);
    let uri = `${this.baseResourceURI}/funds/portfolios/history/performance/${dealId}`;
    let options = { ...this.options };
    let params: any = {};
    params.date = this.convertDate(calculationDate);
    options.params = params;
    options.withCredentials = true;
    return this.http.get<any[]>(uri, options);
  }

  checkPortfolioHistoryDateExistence(calculationDate: Date, portfolioHistoryId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/portfolios/history/check/date-exist`;
    let options = { ...this.options };
    let params: any = {};
    params.portfolioHistoryId = portfolioHistoryId;
    options.params = params;
    options.withCredentials = true;
    return this.http.post<any[]>(uri, this.convertDate(calculationDate), options);
  }
  getPageParams() {
    let params: any = {};
    this.currency == 'fcy' ? (params.fcy = 1) : (params.fcy = 0);
    params.displayedFollowOn = this.displayedFollowOn;
    params.date = this.date;
    if (this.portfolioType != undefined) params.portfolioType = this.portfolioType;
    return params;
  }
  loadPortfolioPage = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/funds/portfolios/page`;
    let currentFilter = this.filter.getValue();
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    if (isNil(this.date)) {
      return this.getAllValuationHistoryDate().pipe(
        switchMap((dates: any[]) => {
          if (dates?.length) {
            this.date = new Date(dates[0]).getTime();
          }
          return this.loadPortfolioPage(requestedPage);
        }),
      );
    }
    !isNil(requestedPage.sortField) ? (params.sortField = requestedPage.sortField) : noop();
    if (!isNil(requestedPage.sortOrder)) {
      params.order = requestedPage.sortOrder == 1 ? 'ASC' : 'DESC';
    }
    !isNil(requestedPage.groupByField) ? (params.groupByField = requestedPage.groupByField) : noop();
    !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();
    this.currency == 'fcy' ? (params.fcy = 1) : (params.fcy = 0);
    params.displayedFollowOn = this.displayedFollowOn;
    if (this.date) {
      params.date = this.date;
    }
    if (this.portfolioType != undefined) params.portfolioType = this.portfolioType;
    options.params = params;

    options.withCredentials = true;
    return this.http.post<any[]>(uri, currentFilter, options);
  };

  downloadFile(fileId): Observable<any> {
    let uri = `${this.baseResourceURI}/files/download/`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.responseType = 'blob';
    return this.http.get<any>(uri + fileId, options);
  }

  public exportAllPortfolios(parameters: any) {
    let uri = `${this.baseResourceURI}/funds/export-portfolios/all`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, parameters, options);
  }

  public exportFilteredPortfolio(parameters: any) {
    let uri = `${this.baseResourceURI}/funds/export-portfolios/filter`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, parameters, options);
  }

  public exportFundPortfolio(fundId: number) {
    let uri = `${this.baseResourceURI}/funds/export-portfolios/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri + fundId, options);
  }

  // public getFilterParameter(): Observable<any> {
  //     let uri = this.baseResourceURI + '/parameters/deals/filter';
  //     let options = {...this.options};
  //     options.withCredentials = true;
  //     return this.http.get(uri, options);
  // }

  public getFilteredPortfolioPage(
    date: Date,
    fcy: number,
    filter: PortfolioFilter,
    page: number,
    itemPerPage: number,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/portfolios/deals`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (date != null) {
      params.date = date;
    }
    if (fcy != null) {
      params.fcy = fcy;
    }

    if (page != null) {
      params.page = page;
    }
    if (itemPerPage != null) {
      params.itemsPerPage = itemPerPage;
    }
    options.params = params;
    return this.http.post<Observable<any>>(uri, filter, options);
  }

  public importFile(file: any): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/import`;
    let formData: FormData = new FormData();
    formData.append('file', file, file.name);
    const req = new HttpRequest('POST', uri, formData, {
      withCredentials: true,
    });
    return this.http.request(req);
  }

  public getConfig(fundId: number) {
    return this.http.get('../../../assets/i18n/default.json');
  }

  public getAllValuationHistoryDate(): Observable<any> {
    let uri = `${this.baseResourceURI}/valuations/calculate-dates`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }

  convertDate(date: Date): number {
    return Date.UTC(date.getFullYear(), date.getMonth(), date.getDate(), date.getHours(), 0, 0, 0);
  }

  public getPortfolioHistoryParameters() {
    let uri = `${this.baseResourceURI}/funds/portfolios/history/parameters`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }
}
