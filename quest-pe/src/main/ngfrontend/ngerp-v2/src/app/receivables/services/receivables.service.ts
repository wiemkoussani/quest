import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, noop, Observable } from 'rxjs';
import { Receivable } from '../models/receivable';
import { ReceivableFilter } from '../models/receivable-filter';
import { PageRequest } from '../../utils/models/page-request';
import { isNil } from 'lodash';
import { PageQuery, ComponentIdentifierForVisibilityEnum } from 'models-lib';
import { TableConfig } from '../receivable-config';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { TranslateService } from '@ngx-translate/core';
import { AuditsService } from '../../utils/services/audits.service';
import { TableColumnEditorBackendService } from '../../table/services/table-column-editor-backend.service';
import { LoanCategoryEnum } from 'src/app/loans/models/LoanCategoryEnum';

@Injectable()
export class ReceivablesService extends BaseHttpService {
  isGlobal: boolean;
  filter: BehaviorSubject<ReceivableFilter> = new BehaviorSubject<ReceivableFilter>(new ReceivableFilter());
  receivableType: string = 'all';

  constructor(
    private httpClient: HttpClient,
    private featueToggleService: FeatureToggleService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private auditService: AuditsService,
    private translate?: TranslateService,
  ) {
    super('');
  }

  setFields(data: any) {
    this.isGlobal = data.isGlobal;
    let filter = new ReceivableFilter();
    if (data.loansType == 'PORTFOLIO') {
      if (!isNil(data.deal)) {
        filter.dealId = data.deal.id;
        filter.companyId = data.company.id;
        filter.readOnly = data.readOnly;
        filter.revisionId = data.revisionId;
        filter.loanCategory = data.loanCategory;
        filter.beneficiaries.push(data.deal.fund.id);
        if(data.deal.cofund!=null){
          filter.beneficiaries.push(data.deal.cofund.id);
        }
        this.filter.next(filter);
      }
      if (!isNil(data.company)) {
        filter.lenders.push(data.company.id);
        this.filter.next(filter);
      }
    } else {
      if (!isNil(data.fund)) {
        filter.loanCategory = data.loanCategory;
        filter.beneficiaries.push(data.fund.id);
        this.filter.next(filter);
      }
    }
  }

  getReceivableTableColumns = () => {
    let tableColumns = TableConfig.getReceivableTableColumns(this.featueToggleService);
    return this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.RECEIVABLE,
      tableColumns,
    );
  };

  loadReceivablePage = (requestedPage: PageQuery): Observable<any> => {
    let currentFilter = this.filter.getValue();
    let uri;
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    if (currentFilter.readOnly) {
      uri = `${this.baseResourceURI}/receivables/page/revision`;
      params.revisionId = currentFilter.revisionId;
    } else {
      uri = `${this.baseResourceURI}/receivables/page`;
      !isNil(requestedPage.sortField) ? (params.sortField = requestedPage.sortField) : noop();
      if (!isNil(requestedPage.sortOrder)) {
        params.order = requestedPage.sortOrder == 1 ? 'ASC' : 'DESC';
      }
      !isNil(requestedPage.groupByField) ? (params.groupByField = requestedPage.groupByField) : noop();
      !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();
      params.receivableType = this.receivableType;
    }
    options.params = params;
    options.withCredentials = true;

    return this.httpClient.post<any[]>(uri, currentFilter, options);
  };
  getOtherParams() {
    let params: any = {};
    params.receivableType = this.receivableType;
    return params;
  }
  public getReceivables(data: any, page: PageRequest): Observable<any> {
    if (data.isGlobal) return this.getPortfolioReceivables(page.pageNumber, page.pageSize, page.sortParameter);
    if (!isNil(data.deal))
      return this.getDealReceivable(data.deal.id, page.pageNumber, page.pageSize, page.sortParameter);
    if (!isNil(data.company))
      return this.getCompanyReceivable(data.company.id, page.pageNumber, page.pageSize, page.sortParameter);
  }

  public getDealReceivable(
    id: number,
    page: number = null,
    itemPerPage: number = null,
    displayReceivablesParam: string,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/deals/receivables/${id}?displayReceivablesParam=${displayReceivablesParam}`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (itemPerPage !== null) {
      params.itemPerPage = itemPerPage;
    }
    if (page !== null) {
      params.page = page;
    }
    options.params = params;
    return this.httpClient.get<any>(uri, options);
  }

  public getCompanyReceivable(
    id: number,
    page: number = null,
    itemPerPage: number = null,
    displayReceivablesParam: string,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/receivables/${id}?displayReceivablesParam=${displayReceivablesParam}`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (itemPerPage !== null) {
      params.itemPerPage = itemPerPage;
    }
    if (page !== null) {
      params.page = page;
    }
    options.params = params;
    return this.httpClient.get<any>(uri, options);
  }

  public getReceivableParameters(fundId?): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/receivable`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (!isNil(fundId)) {
      params.fundId = fundId;
    }
    options.params = params;
    return this.httpClient.get<any>(uri, options);
  }

  public saveReceivable(data: any, receivable: Receivable): Observable<any> {
    if (data.loanCategory == LoanCategoryEnum.PORTFOLIO) {
      if (!isNil(data.deal)) return this.saveDealReceivable(data.deal.id, receivable);
    } else if (data.loanCategory == LoanCategoryEnum.INVESTORS) {
      return this.saveInvestorsReceivable(receivable);
    } else {
      return this.saveGlobalReceivable(receivable);
    }
  }

  public saveDealReceivable(id: number, receivable: Receivable): Observable<any> {
    let uri = `${this.baseResourceURI}/deals/receivables/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, receivable, options);
  }

  public saveGlobalReceivable(receivable: Receivable): Observable<any> {
    let uri = `${this.baseResourceURI}/portfolios/receivables`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, receivable, options);
  }

  public saveInvestorsReceivable(receivable: Receivable): Observable<any> {
    let uri = `${this.baseResourceURI}/receivables/investors`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, receivable, options);
  }

  public deleteReceivable = (id: number): Observable<{}> => {
    let uri = `${this.baseResourceURI}/portfolios/receivables`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete(`${uri}/${id}`, options);
  };

  public getAlerts(page: number = null, itemPerPage: number = null, displayAlertsParam: string): Observable<any> {
    let uri = `${this.baseResourceURI}/portfolios/alerts`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (itemPerPage !== null) {
      params.itemPerPage = itemPerPage;
    }
    if (page !== null) {
      params.page = page;
    }
    if (displayAlertsParam !== null) {
      params.displayAlertsParam = displayAlertsParam;
    }
    options.params = params;
    return this.httpClient.get<any>(uri, options);
  }

  public checkCompanyFundCombination(fundId: number, companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/portfolios/validation/fund/${fundId}/company/${companyId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }

  public getPortfolioReceivables(
    page: number = null,
    itemPerPage: number = null,
    displayReceivablesParam: string,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/portfolios/receivables`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (itemPerPage !== null) {
      params.itemPerPage = itemPerPage;
    }
    if (page !== null) {
      params.page = page;
    }
    if (displayReceivablesParam !== null) {
      params.displayReceivablesParam = displayReceivablesParam;
    }
    options.params = params;
    return this.httpClient.get<any>(uri, options);
  }

  public getReceivablesFilterParams(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/receivable/filter`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }

  public getFilteredReceivables(page: PageRequest, filter: ReceivableFilter): Observable<any> {
    let uri = `${this.baseResourceURI}/receivables/filter`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (page.pageSize !== null) {
      params.itemsPerPage = page.pageSize;
    }
    if (page.pageNumber !== null) {
      params.page = page.pageNumber;
    }
    options.params = params;
    return this.httpClient.post<any>(uri, filter, options);
  }

  public searchCompanies(word: string): Observable<any> {
    let uri = `${this.baseResourceURI}/africinvest-entities/companies`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.word = word;
    options.params = params;
    return this.httpClient.get<any>(uri, options);
  }

  public checkJointsOnDelete = (id: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/portfolios/receivable/check-entity-joints/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  };

  public convertAmountToFundCcyAmount(receivable: Receivable): Observable<any> {
    let uri = `${this.baseResourceURI}/receivables/convert/amount`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, receivable, options);
  }
}
