import { Injectable } from '@angular/core';
import { HttpClient, HttpEvent, HttpRequest } from '@angular/common/http';
import { BehaviorSubject, noop, Observable } from 'rxjs';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { Contact, DealCheckDto, DealFilter, PageQuery, ComponentIdentifierForVisibilityEnum } from 'models-lib';
import { isNil } from 'lodash';
import { TableConfig } from '../deal.config';
import { concatMap, switchMap, tap } from 'rxjs/operators';
import { saveAs } from 'file-saver';
import { Company } from 'src/app/company/models/company';
import { TranslateService } from '@ngx-translate/core';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { TableColumnEditorBackendService } from '../../table/services/table-column-editor-backend.service';
import { TableDirective } from 'utils-lib';
import { ExportBackendService } from '../../utils/services/export/export.backend.service';
import { CompanyService } from '../../company/services/company.service';
import { ActiveFundsService } from '../../fund/services/active-funds.service';

@Injectable()
export class DealService extends BaseHttpService {
  tableColumnEditorType = ComponentIdentifierForVisibilityEnum.DEALS;
  dealType: number;
  displayFollowOn: string = 'false';
  filter: BehaviorSubject<DealFilter | null> = new BehaviorSubject<DealFilter | null>(new DealFilter());

  constructor(
    private httpClient: HttpClient,
    private exportBackendService: ExportBackendService,
    private translate: TranslateService,
    private featureToggleService: FeatureToggleService,
    private companyService: CompanyService,
    private fundService: ActiveFundsService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
  ) {
    super('');
  }

  getDealTeamParmaters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/deal-teams`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.httpClient.get<any>(uri, options);
  }

  getDealTeamParametersByWorkflow(workflowId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/deal-teams/${workflowId}`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.httpClient.get<any>(uri, options);
  }

  // getFilterParameters(): Observable<any> {
  //     let uri = this.baseResourceURI + '/parameters/deals/filter';
  //     let options = {...this.options};
  //     options.withCredentials = true;

  //     return this.httpClient.get<any>(uri, options);
  // }

  getCompanyAndDealParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/companies-and-deals`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.httpClient.get<any>(uri, options);
  }

  downloadFile(fileId): Observable<any> {
    let uri = `${this.baseResourceURI}/files/download/`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.responseType = 'blob';
    return this.httpClient.get<any>(uri + fileId, options);
  }

  public getInvestmentTypesParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/investment-types`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  saveNewCompanyAndDeal(companyAndDeal): Observable<any> {
    let uri = `${this.baseResourceURI}/companies-and-deals`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.httpClient.post(uri, companyAndDeal, options);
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
    return this.httpClient.request(req);
  }

  removeDeal = (dealId): Observable<any> => {
    let uri = `${this.baseResourceURI}/deals/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.httpClient.delete(uri, options);
  };

  downloadDocument(id: number): Observable<Blob> {
    let uri = `${this.baseResourceURI}/files/download/`;
    return this.httpClient.get(uri + id, {
      responseType: 'blob',
      headers: this.options,
      withCredentials: true,
    });
  }

  checkDealNameExistence(dealNameCheckDto: DealCheckDto): Observable<any> {
    let uri = `${this.baseResourceURI}/deals/check/name-existence`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, dealNameCheckDto, options);
  }

  checkFollowOnInvestment(dealNameCheckDto: DealCheckDto): Observable<any> {
    let uri = `${this.baseResourceURI}/deals/check/follow-on-investment`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, dealNameCheckDto, options);
  }

  checkCompanyShortNameExistence(shortName: string): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/check/shortname-existence`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, shortName, options);
  }

  loadDealsPage = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/deals/page`;
    let currentFilter = this.filter.getValue();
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
    params.displayedFollowOn = this.displayFollowOn;
    if (this.dealType == 0) params.dealType = 'all';
    else if (this.dealType == 1) params.dealType = 'active';
    else params.dealType = 'dead';
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post<any[]>(uri, currentFilter, options);
  };

  getDealsTableColumns = () => {
    let tableColumns = TableConfig.getDealsTableColumns(this.featureToggleService);
    return this.tableColumnEditorBackendService.getTableColumnsDynamically(this.tableColumnEditorType, tableColumns);
  };

  getFieldMapping = () => {
    return TableConfig.getFieldMapping();
  };

  public getLastUsedWorkflowDealsSnapshot(
    page: number = null,
    itemsPerPage: number = null,
    relatedWorkflowVersion: boolean,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-workflows/kanban`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (page != null) {
      params.page = page;
    }
    if (itemsPerPage != null) {
      params.itemPerPage = itemsPerPage;
    }
    params.relatedWorkflowVersion = relatedWorkflowVersion;
    options.params = params;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getDealsSnapshotByCustomWorkflow(
    page: number = null,
    customWorkflowId: number,
    itemsPerPage: number = null,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-workflows/kanban/${customWorkflowId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (page != null) {
      params.page = page;
    }
    if (itemsPerPage != null) {
      params.itemPerPage = itemsPerPage;
    }
    options.params = params;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getDealKanbanSection(
    page: number,
    itemsPerPage: number,
    dealStatus: string,
    workflowDefinitionId: number,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-workflows/kanban/section/${workflowDefinitionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (page != null) {
      params.page = page;
    }
    if (itemsPerPage != null) {
      params.itemPerPage = itemsPerPage;
    }
    if (dealStatus != null) {
      params.status = dealStatus;
    }
    options.params = params;
    return this.httpClient.post<Observable<any>>(uri, null, options);
  }

  getSnapshotFilterParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/deals/snapshot/filter`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.httpClient.get<any>(uri, options);
  }

  getFiltredDealKanban(customWorkflowId: number, filter: any, itemPerPage: number, page: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-workflows/kanban/filter/${customWorkflowId}`;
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
    const filterAndWorkflowCluster = { filter, customWorkflowId };
    return this.httpClient.post<any>(uri, filterAndWorkflowCluster, options);
  }

  getFiltredDealKanbanSection(
    customWorkflowId: number,
    filter: any,
    itemPerPage: number,
    page: number,
    dealStatus: string,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-workflows/kanban/section/filter/${customWorkflowId}`;
    let options = { ...this.options };
    let params: any = {};

    if (itemPerPage !== null) {
      params.itemPerPage = itemPerPage;
    }
    if (page !== null) {
      params.page = page;
    }
    if (dealStatus != null) {
      params.status = dealStatus;
    }
    options.params = params;
    options.withCredentials = true;
    const filterAndWorkflow = { filter, workflowDefinitionId: customWorkflowId };
    return this.httpClient.post<any>(uri, filterAndWorkflow, options);
  }

  getDealsSnapshotByCustomWorklflowAndStructure(
    page: number = null,
    itemsPerPage: number,
    customWorkflowId: number,
    workflowDefinitionId: number,
    isCombineMode: boolean,
    isSynonymMode: boolean,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-workflows/kanban/definition/${customWorkflowId}/${workflowDefinitionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (page != null) {
      params.page = page;
    }
    if (itemsPerPage != null) {
      params.itemPerPage = itemsPerPage;
    }
    params.isCombineMode = isCombineMode;
    params.isSynonymMode = isSynonymMode;
    options.params = params;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  saveCompany(company: Company): Observable<any> {
    let uri = `${this.baseResourceURI}/companies`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, company, options);
  }

  getCompany(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public checkJointsOnDelete = (id: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/deals/check-entity-joints/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  };

  public generateDeleteTask = (dealId: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/deals/delete-manual-tasks`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, dealId, options);
  };

  getDefaultCurrency(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/default-currencies`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }

  public saveRelatedDeal(dealId: number, deal: any): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/related-deals/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, deal, options);
  }

  getDeals(): Observable<any> {
    let uri = `${this.baseResourceURI}/deals/active`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  getDealSourcesByDealId(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deals/${dealId}/sources`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  saveDealSource(dealId: number, dealSource: any): Observable<any> {
    let uri = `${this.baseResourceURI}/deals/${dealId}/sources`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, dealSource, options);
  }

  deleteDealSource(dealSourceId: number, dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deals/sources/${dealSourceId}/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete<Observable<any>>(uri, options);
  }

  public getDealSourceParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/deals/source-type`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  validateOpportunity(taskToBeValidated): Observable<any> {
    let uri = `${this.baseResourceURI}/tasks-opportunities/validate-opportunity`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.httpClient.post(uri, taskToBeValidated, options);
  }
  getCompanyIdFromDealId(id: number): Observable<number> {
    let uri = `${this.baseResourceURI}/deals/${id}/company/`;
    return this.httpClient.get<number>(uri);
  }
  getFundDetails(id: number) {
    return this.fundService.getSummaryOfFund(id);
  }
}
