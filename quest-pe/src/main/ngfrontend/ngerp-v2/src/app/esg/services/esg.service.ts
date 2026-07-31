import { Injectable } from '@angular/core';
import { HttpClient, HttpRequest } from '@angular/common/http';
import { BehaviorSubject, noop, Observable, Subject } from 'rxjs';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { EsgActionPlan } from '../models/esg-action-plan';
import { FicheESG } from '../models/fiche-esg';
import { IncidentParameters } from '../models/incident-parameters';
import { ImpactDataFilter } from '../models/impact-data-filter';
import { ActionPlanFilter } from '../models/actionplan-filter';
import { TableConfig } from '../components/esg/esg-config';
import { ComponentIdentifierForVisibilityEnum, PageQuery } from 'models-lib';
import { isNil } from 'lodash';
import { switchMap, tap } from 'rxjs/operators';
import { saveAs } from 'file-saver';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { TranslateService } from '@ngx-translate/core';
import { AuditsService } from '../../utils/services/audits.service';
import { TableColumn } from '../../utils/models/table-column';
import { TableColumnEditorBackendService } from '../../table/services/table-column-editor-backend.service';
import { TableColumnFilterUtilService } from '../../utils/services/table/TableColumnFilterUtilService';
import { APSValuation } from '../models/APSValuation';

@Injectable()
export class EsgService extends BaseHttpService {
  filter: BehaviorSubject<ActionPlanFilter> = new BehaviorSubject<ActionPlanFilter>(new ActionPlanFilter());
  isGlobal: boolean;
  private subject = new Subject<any>();
  private updateNotification = new Subject<string>();
  private closeWindowNotification = new Subject<any>();
  private openPNWindowNotification = new Subject<any>();
  private currentDynamicTable: ComponentIdentifierForVisibilityEnum;

  constructor(
    private http: HttpClient,
    private featureToggleService: FeatureToggleService,
    private tableColumnFilterUtilService: TableColumnFilterUtilService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
  ) {
    super('');
  }

  setFields(data: any) {
    this.isGlobal = data.isGlobal;
    let filter = new ActionPlanFilter();
    filter.readOnly = data.readOnly;
    filter.revisionId = data.revisionId;
    filter.companyId = data.companyId;
    if (data.dealRelated) {
      filter.dealId = data.dealId;
    } else if (data.companyRelated) {
      filter.companies.push(data.companyId);
    }
    if (data.isEsgActionPlan && this.featureToggleService.isApplicable('ACTION_PLAN_MODE.ESG')) {
      filter.planCategoryEnumType = [];
      filter.planCategoryEnumType.push('ESG');
    }
    this.filter.next(filter);
  }

  getActionPlanTableColumns = () => {
    let tableColumns: TableColumn[] = [];
    this.currentDynamicTable = ComponentIdentifierForVisibilityEnum.ESGACTIONPLANOTHERS;
    tableColumns = TableConfig.getOtherActionPlansTableColumns(this.featureToggleService);
    if (!this.isGlobal) {
      tableColumns = this.tableColumnFilterUtilService.removeElementWithKeyEqual(tableColumns, 'header', [
        TableConfig.COMPANY,
      ]);
    }
    return this.tableColumnEditorBackendService.getTableColumnsDynamically(this.currentDynamicTable, tableColumns);
  };

  loadActionPlanPage = (requestedPage: PageQuery): Observable<any> => {
    let currentFilter = this.filter.getValue();
    let uri;
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    if (currentFilter.readOnly) {
      console.log(currentFilter);
      uri = `${this.baseResourceURI}/portfolios/action-plans/page/revision`;
      params.revisionId = currentFilter.revisionId;
    } else {
      uri = `${this.baseResourceURI}/portfolios/action-plans/page`;
      !isNil(requestedPage.sortField) ? (params.sortField = requestedPage.sortField) : noop();
      if (!isNil(requestedPage.sortOrder)) {
        params.order = requestedPage.sortOrder == 1 ? 'ASC' : 'DESC';
      }
      !isNil(requestedPage.groupByField) ? (params.groupByField = requestedPage.groupByField) : noop();
      !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();
    }
    options.params = params;
    options.withCredentials = true;
    return this.http.post<any[]>(uri, currentFilter, options);
  };

  getImpactsList(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/impacts/deals/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(uri, options);
  }

  getCompanyImpactsList(companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/impacts/companies/${companyId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(uri, options);
  }

  getCompanyParameters(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/financial-and-impact`;
    let options = { ...this.options };
    let params: any = {};
    params.dealId = dealId;
    options.params = params;
    options.withCredentials = true;
    return this.http.get<any>(uri, options);
  }

  getParametersByCompany(companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/companies/financial-and-impact`;
    let options = { ...this.options };
    let params: any = {};
    params.companyId = companyId;
    options.params = params;
    options.withCredentials = true;
    return this.http.get<any>(uri, options);
  }

  getImpactById(impactId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/impacts/${impactId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(uri, options);
  }

  getBankingImpactById(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/impacts/banking/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(uri, options);
  }

  getCompanyName(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deals/${dealId}/company-name`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(uri, options);
  }

  saveBankingImpact(bankingImpact: any): Observable<any> {
    let uri = `${this.baseResourceURI}/impacts/banking`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri, bankingImpact, options);
  }

  getClassicImpactById(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/impacts/classic/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(uri, options);
  }

  saveClassicImpact(classicImpact: any): Observable<any> {
    let uri = `${this.baseResourceURI}/impacts/classic`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri, classicImpact, options);
  }

  getInsuranceImpactById(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/impacts/insurances/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(uri, options);
  }

  saveInsuranceImpact(insuranceImpact: any): Observable<any> {
    let uri = `${this.baseResourceURI}/impacts/insurances`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri, insuranceImpact, options);
  }

  checkIfImpactDataExist(dealId: number, year: number): Observable<any> {
    let uri = `${this.baseResourceURI}/impacts/check/exists`;
    let options = { ...this.options };
    let params: any = {};
    params.dealId = dealId;
    params.year = year;
    options.params = params;
    options.withCredentials = true;
    return this.http.get<any>(uri, options);
  }

  checkIfCompanyImpactDataExist(companyId: number, year: number): Observable<any> {
    let uri = `${this.baseResourceURI}/impacts/check/exists/companies`;
    let options = { ...this.options };
    let params: any = {};
    params.companyId = companyId;
    params.year = year;
    options.params = params;
    options.withCredentials = true;
    return this.http.get<any>(uri, options);
  }

  sendMessage(financial: EsgActionPlan) {
    this.subject.next(financial);
  }

  clearMessage() {
    this.subject.next(true);
  }

  getMessage(): Observable<EsgActionPlan> {
    return this.subject.asObservable();
  }

  public getEsgActionPlansByCompany(id: number, page: number, itemPerPage: number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/esg/${id}/action-plan`;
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
    return this.http.get<Observable<any>>(uri, options);
  }

  public saveEsgActionPlan(esgActionPlan: EsgActionPlan, dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/esg/${dealId}/action-plan`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri, esgActionPlan, options);
  }

  public saveCompanyEsgActionPlan(esgActionPlan: EsgActionPlan, companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/esg/${companyId}/action-plan`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri, esgActionPlan, options);
  }

  public removeActionPlan(actionPlanId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/portfolios/action-plans/${actionPlanId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete<any>(uri, options);
  }

  public getActionPlanParameter(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/esg-action-plan`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getActionPlans(page: number, itemPerPage: number, sortParam: any): Observable<any> {
    let uri = `${this.baseResourceURI}/portfolios/action-plans`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (page != null) {
      params.page = page;
    }
    if (itemPerPage != null) {
      params.itemPerPage = itemPerPage;
    }
    if (sortParam != null) {
      params.sortParam = sortParam;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }

  public saveESGActionPlan(esgActionPlan: EsgActionPlan): Observable<any> {
    let uri = `${this.baseResourceURI}/portfolios/action-plans`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri, esgActionPlan, options);
  }

  /**
   * here
   *
   * @param requestedPage
   */
  exportAllActionPlans(requestedPage: PageQuery) {
    let uri = `${this.baseResourceURI}/portfolios/action-plans/export`;
    let currentFilter = this.filter.getValue();
    let options = { ...this.options };
    let params: any = {};
    !isNil(requestedPage.sortField) ? (params.sortField = requestedPage.sortField) : noop();
    if (!isNil(requestedPage.sortOrder)) {
      params.order = requestedPage.sortOrder == 1 ? 'ASC' : 'DESC';
    }
    !isNil(requestedPage.groupByField) ? (params.groupByField = requestedPage.groupByField) : noop();
    !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();
    options.params = params;
    options.withCredentials = true;
    this.http
      .post<Observable<any>>(uri, currentFilter, options)
      .pipe(
        switchMap((document: any) => this.downloadDocument(document['id'])),
        tap((document) => {
          const data = new Blob([document], { type: 'application/octet-stream' });
          saveAs(data, 'ESGActionPlan.csv');
        }),
      )
      .subscribe();
  }

  downloadDocument(id: number): Observable<Blob> {
    let uri = `${this.baseResourceURI}/files/download/`;
    return this.http.get(uri + id, {
      responseType: 'blob',
      headers: this.options,
      withCredentials: true,
    });
  }

  public exportFicheESG(dealId: number) {
    let uri = `${this.baseResourceURI}/deal-companies/esg/${dealId}/fiche/export`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, options);
  }

  public getActionPlanParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/portfolios/action-plans/parameters`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getFilteredActionPlans(page: number, itemPerPage: number, filter: any): Observable<any> {
    let uri = `${this.baseResourceURI}/portfolios/action-plans/filter`;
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

  public getFicheEsgParameter(dealId): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/${dealId}/fiche-esg`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getFicheEsgParameterAtSpecificRevision(dealId, revisionId): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/${dealId}/fiche-esg/revision/${revisionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getFicheEsgParameterByCompany(compayId): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/companies/${compayId}/fiche-esg`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  // public getParameters(): Observable<any> {
  //     let uri = this.baseResourceURI + '/parameters/company';
  //     let options = { ...this.options };
  //     options.withCredentials = true;
  //     return this.http.get<Observable<any>>(uri, options);
  //   }
  public getFicheEsg(dealId): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/esg/${dealId}/fiche`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getFicheEsgAtSpecificRevision(dealId, revisionId): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/esg/${dealId}/fiche/revision/${revisionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getFicheEsgByCompany(companyId): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/esg/${companyId}/fiche`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public saveEsg(ficheESG: FicheESG, dealId): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/esg/${dealId}/fiche`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri, ficheESG, options);
  }

  public saveCompanyEsg(ficheESG: FicheESG, companyId): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/esg/${companyId}/fiche`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri, ficheESG, options);
  }

  public getIncidentParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/incident`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<IncidentParameters>>(uri, options);
  }

  public getRiskRatingParameter(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/risk-rating`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getEnhancementParameter(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/enhancement`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  getPortfolioImpactsList(itemPerPage: number, page: number, sortParam: string = null): Observable<any> {
    let uri = `${this.baseResourceURI}/portfolios/impacts`;
    let options = { ...this.options };
    let params: any = {};

    if (itemPerPage !== null) {
      params.itemPerPage = itemPerPage;
    }
    if (page !== null) {
      params.page = page;
    }
    if (sortParam !== null) {
      params.sortParam = sortParam;
    }
    options.params = params;
    options.withCredentials = true;

    return this.http.get<any>(uri, options);
  }

  public getImpactParameter(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/impacts`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getFilteredImpacts(page: number, itemPerPage: number, filter: ImpactDataFilter): Observable<any> {
    let uri = `${this.baseResourceURI}/impacts/filter`;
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

  removeImpact(impactId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/impacts/${impactId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete<any>(uri, options);
  }

  sendUpdateNotification(des?: string) {
    this.updateNotification.next(des);
  }

  getUpdateNotification() {
    return this.updateNotification.asObservable();
  }

  sendCloseWindowNotification(type) {
    this.closeWindowNotification.next(type);
  }

  getCloseWindowNotification() {
    return this.closeWindowNotification.asObservable();
  }

  sendOpenPNWindowNotification(data) {
    console.log(data);
    this.openPNWindowNotification.next(data);
    console.log(this.openPNWindowNotification);
  }

  getOpenPNWindowNotification() {
    return this.openPNWindowNotification.asObservable();
  }

  public importFile(file: any): Observable<any> {
    let uri = `${this.baseResourceURI}/impacts/import`;
    let formData: FormData = new FormData();
    formData.append('file', file, file.name);
    const req = new HttpRequest('POST', uri, formData, {
      withCredentials: true,
    });
    return this.http.request(req);
  }

  getCurrentDynamicTable() {
    return this.currentDynamicTable;
  }

  public getGptPredictedAPSRisksAndOpportunities(dealId: number, apsValuation: APSValuation): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/esg/${dealId}/ai-autofill`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, apsValuation, options);
  }
}
