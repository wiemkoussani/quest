import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { PageQuery } from '../models/PageQuery';
import { BehaviorSubject, noop, Observable } from 'rxjs';
import { HttpClient, HttpHeaders, HttpRequest } from '@angular/common/http';
import { MetricTemplateInstance } from '../models/MetricTemplateInstance';
import { MetricValue } from '../models/metric-value';
import { MetricConfiguration } from '../models/metric-configuration';
import { MetricFilter } from '../models/metric-filter';
import { MetricIdentifiers } from '../models/metric-identifiers';
import { isNil } from 'lodash';
import { MetricRule } from '../models/metric-rule';
import { Template } from '../models/template';
import { MetricResolutionDto } from 'src/app/tasks/models/MetricResolutionDto';
import { MetricFilterParams } from '../models/metric-filter-params';
import { TableConfig } from '../metric.config';
import { DealMetricInfo } from '../../pipeline/models/DealMetricInfo';
import { MetricListFilter } from '../models/metricsListFilter';
import { ComponentIdentifierForVisibilityEnum } from 'models-lib';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { TableColumnEditorBackendService } from 'src/app/table/services/table-column-editor-backend.service';
import { AiInsightDTO } from '../../ia-chat/models/AiInsightDTO';

@Injectable({
  providedIn: 'root',
})
export class MetricInstanceService extends BaseHttpService {
  filter: BehaviorSubject<MetricFilter | null> = new BehaviorSubject<MetricFilter | null>(new MetricFilter());
  data: any;
  metricsFilter: BehaviorSubject<MetricListFilter | null> = new BehaviorSubject<MetricListFilter | null>(
    new MetricListFilter(null),
  );
  constructor(
    private httpClient: HttpClient,
    private toggle: FeatureToggleService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
  ) {
    super('');
  }

  setFields(id, selectedCategory, entryField) {
    this.data = { companyId: id, category: selectedCategory, entryField };
  }

  getActiveMetricsTableColumns = () => {
    let tableColumns = TableConfig.getMetricsTableColumns(this.toggle);
    return this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.PORTFOLIO_METRICS,
      tableColumns,
    );
  };

  getMetricsPage = (requestedPage: PageQuery, category: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/metric-template-instances/list`;
    let options = { ...this.options };
    let params: any = {};
    params.category = category ?? null;
    params.page = requestedPage.pageNumber;
    params.itemsPerPage = requestedPage.pageSize;
    params.order = 'DESC';
    !isNil(requestedPage.sortField) ? (params.sortField = requestedPage.sortField) : noop();
    if (!isNil(requestedPage.sortOrder)) {
      params.order = requestedPage.sortOrder == 1 ? 'ASC' : 'DESC';
    }
    !isNil(requestedPage.groupByField) ? (params.groupByField = requestedPage.groupByField) : noop();
    !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();

    options.params = params;

    let filter = this.metricsFilter.getValue();
    return this.httpClient.post<any[]>(uri, filter, options);
  };

  getLastMetricInstance(companyId: number, templateId: number, identifier: string): Observable<any> {
    let uri = `${this.baseResourceURI}/company-metric-template-instances/${companyId}/templates/${templateId}/periods/${identifier}/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any[]>(uri, options);
  }

  getMetricsPageByCompany = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/company-metric-template-instances/page`;
    let options = { ...this.options };
    let params: any = {};
    if (!isNil(this.data.entryField)) {
      params.entryField = this.data.entryField;
    }
    if (!isNil(this.data.category)) {
      params.category = this.data.category;
    }
    if (!isNil(this.data.companyId)) {
      params.companyId = this.data.companyId;
    }
    !isNil(requestedPage.sortField) ? (params.sortField = requestedPage.sortField) : noop();
    if (!isNil(requestedPage.sortOrder)) {
      params.order = requestedPage.sortOrder == 1 ? 'ASC' : 'DESC';
    }
    !isNil(requestedPage.groupByField) ? (params.groupByField = requestedPage.groupByField) : noop();
    !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();
    params.page = requestedPage.pageNumber;
    params.itemsPerPage = requestedPage.pageSize;
    options.params = params;
    return this.httpClient.get<any>(uri, options);
  };

  saveMetricInstance(metricInstance): Observable<any> {
    let uri = `${this.baseResourceURI}/metric-template-instances`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, metricInstance, options);
  }

  updateMetricInstance(metricInstanceId: number, metricInstance: MetricTemplateInstance): Observable<any> {
    let uri = `${this.baseResourceURI}/metric-template-instances/${metricInstanceId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.put(uri, metricInstance, options);
  }

  deleteMetric(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/metric-template-instances/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete<any>(uri, options);
  }

  searchMetricTemplateInstance(companyId: number, periodIdentifier: string): Observable<any> {
    let uri = `${this.baseResourceURI}/comparator/metric-template-instances`;
    let options = { ...this.options };
    let params: any = {};
    params.companyId = companyId;
    params.periodIdentifier = periodIdentifier;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  }

  saveMetricValue(metricValue: MetricValue): Observable<any> {
    let uri = `${this.baseResourceURI}/metrics-values`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, metricValue, options);
  }

  saveMetricValueWithConversion(metricValue: MetricValue, dealMetricInfo: DealMetricInfo): Observable<any> {
    let uri = `${this.baseResourceURI}/metrics-values/convert`;
    let body = { metricValue, dealMetricInfo };
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, body, options);
  }

  saveMultipleMetricValue(metricValues: MetricValue[], dealMetricInfo: DealMetricInfo): Observable<any> {
    let uri = `${this.baseResourceURI}/metrics-values/multiple`;
    let body = { metricValues, dealMetricInfo };
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, body, options);
  }

  saveMetricUnit(metricValue: MetricValue): Observable<any> {
    let uri = `${this.baseResourceURI}/metrics-values/metric-unit`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, metricValue, options);
  }

  removeDuplicatesIdentifier(input: MetricIdentifiers[]): MetricIdentifiers[] {
    const result = [];
    for (let i = 0; i < input.length; i++) {
      if (result.some((element) => element.identifier == input[i].identifier)) continue;
      result.push(input[i]);
    }
    return result;
  }

  saveMetricConfigIdentifiersSet(companyId: number, category: string, dtos: MetricIdentifiers[]): Observable<any> {
    dtos = this.removeDuplicatesIdentifier(dtos);
    let uri = `${this.baseResourceURI}/company-metrics-configurations/${companyId}/identifiers-set`;
    let options = { ...this.options };
    let params: any = {};
    params.category = category;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post(uri, dtos, options);
  }

  saveMetricConfiguration(companyId: number, config: MetricConfiguration): Observable<any> {
    let uri = `${this.baseResourceURI}/company-metrics-configurations/${companyId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, config, options);
  }

  saveEntryMetricConfiguration(companyId: number, config: MetricConfiguration): Observable<any> {
    let uri = `${this.baseResourceURI}/company-metrics-configurations/${companyId}/entry`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, config, options);
  }

  getCompanyMetricConfiguration(companyId: number, category: string): Observable<any> {
    let uri = `${this.baseResourceURI}/company-metrics-configurations/${companyId}`;
    let options = { ...this.options };
    let params: any = {};
    params.category = category;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  }

  getCompanyEntryMetricConfiguration(companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/company-metrics-configurations/${companyId}/entry`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  }

  getMetricParams(companyId: number, category: string): Observable<any> {
    let uri = `${this.baseResourceURI}/company-metrics/${companyId}/parameters`;
    let options = { ...this.options };
    let params: any = {};
    params.category = category;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  }

  getEntryMetricParams(companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/company-metrics/${companyId}/entry-parameters`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  }

  getMetricsByCompany = (companyId: number, category: string, filterParams: MetricFilterParams): Observable<any> => {
    let uri = `${this.baseResourceURI}/company-metrics/${companyId}`;
    let currentFilter = this.filter.getValue();
    let options = { ...this.options };
    let params: any = {};
    params.category = category;
    options.params = params;
    options.withCredentials = true;
    let metricFilter: any = {};
    Object.assign(metricFilter, currentFilter);
    currentFilter.dealMetricInfo = filterParams.dealMetricInfo;
    if (metricFilter.templates.length == 0) {
      filterParams.templates.map((template) => metricFilter.templates.push({ id: template.id }));
    }
    return this.httpClient.post<any[]>(uri, currentFilter, options);
  };

  getMetricsByCompanyIdAndTemplateIdAndCategory(
    companyId: number,
    category: string,
    templateId: number,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/company-metrics/${companyId}`;
    let currentFilter = this.filter.getValue();
    let options = { ...this.options };
    let params: any = {};
    params.category = category;
    options.params = params;
    options.withCredentials = true;
    let tmpFilter: MetricFilter = new MetricFilter();
    Object.assign(tmpFilter, currentFilter);
    tmpFilter.templates = [];
    tmpFilter.templates.push({ id: templateId });
    return this.httpClient.post<any[]>(uri, tmpFilter, options);
  }

  getReviewsByMetricTemplateInstance = (metricTemplateInstanceId: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/metrics-reviews/${metricTemplateInstanceId}/excel-like`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any[]>(uri, options);
  };

  getEntryMetricsByCompany = (companyId: number, category: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/company-metrics/${companyId}/entry`;
    let currentFilter = this.filter.getValue();
    let options = { ...this.options };
    let params: any = {};
    params.category = category;
    options.params = params;

    options.withCredentials = true;
    return this.httpClient.post<any[]>(uri, currentFilter, options);
  };

  verifyExistIdentifier(companyId: number, identifier: string, category: string): Observable<any> {
    let uri = `${this.baseResourceURI}/company-metrics/${companyId}/verify/exist-identifier`;
    let options = { ...this.options };
    let params: any = {};
    params.category = category;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post(uri, identifier, options);
  }

  updateMetricFormula(metricValue: MetricValue): Observable<any> {
    let uri = `${this.baseResourceURI}/metrics-values/metric-formula`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, metricValue, options);
  }

  reCalculateFormula(metricValue: MetricValue): Observable<any> {
    let uri = `${this.baseResourceURI}/metrics-values/recalculate-formula`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, metricValue, options);
  }

  checkExistMetricTemplateInstance(metricInstance: MetricTemplateInstance): Observable<any> {
    let url = `${this.baseResourceURI}/metric-template-instances/check/exist`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(url, metricInstance, options);
  }

  saveMetricRule(rule: MetricRule): Observable<any> {
    let uri = `${this.baseResourceURI}/metrics-rules`;
    let options = { ...this.options };
    let params: any = {};
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post<any[]>(uri, rule, options);
  }

  getAllMetricRules(): Observable<any> {
    let url = `${this.baseResourceURI}/metrics-rules`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(url, options);
  }

  deleteMetricRule(ruleId: number): Observable<any> {
    let url = `${this.baseResourceURI}/metrics-rules/${ruleId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete<any>(url, options);
  }

  getMetricRulesByCompany(companyId: number, category: string): Observable<any> {
    let url = `${this.baseResourceURI}/metrics-rules/companies/${companyId}`;
    let options = { ...this.options };
    let params: any = {};
    params.category = category;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<any>(url, options);
  }

  getAllIdentifiers(companyId: number, category: string): Observable<any> {
    let url = `${this.baseResourceURI}/company-metrics/${companyId}/identifiers`;
    let options = { ...this.options };
    let params: any = {};
    params.category = category;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<any>(url, options);
  }

  getAllHiddenIdentifiers(companyId: number, category: string): Observable<any> {
    let url = `${this.baseResourceURI}/company-metrics/${companyId}/hidden-identifiers`;
    let options = { ...this.options };
    let params: any = {};
    params.category = category;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<any>(url, options);
  }

  hidePeriod(companyId: number, category: string, identifier: any): Observable<any> {
    let url = `${this.baseResourceURI}/company-metrics/${companyId}/hide-metric-period`;
    let options = { ...this.options };
    let params: any = {};
    params.category = category;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post<any>(url, identifier, options);
  }

  removeIdentifier(companyId: any, category: any, identifier: any) {
    let url = `${this.baseResourceURI}/company-metric-template-instances/${companyId}/identifier`;
    let options = { ...this.options };
    let params: any = {};
    params.category = category;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post<any>(url, identifier, options);
  }

  exportMetrics(companyId: number, category: string, filter: MetricFilter): Observable<any> {
    let url = `${this.baseResourceURI}/metrics/exports/${companyId}`;
    let options = { ...this.options };
    let params: any = {};
    params.category = category;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post<any>(url, filter, options);
  }

  downloadFile(id: number): Observable<Blob> {
    let uri = `${this.baseResourceURI}/files/download/`;
    return this.httpClient.get(uri + id, {
      responseType: 'blob',
      withCredentials: true,
    });
  }

  exportTemplateExcel(companyId: number, category: string, filter: MetricFilter): Observable<any> {
    let url = `${this.baseResourceURI}/metrics/exports/templates/${companyId}/${category}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(url, filter, options);
  }

  exportTemplateReview(companyId: number, category: string, filter: MetricFilter): Observable<any> {
    let url = `${this.baseResourceURI}/metrics/exports/templates/reviews/${companyId}/${category}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(url, filter, options);
  }

  getAllTemplatesByCompanyIdAndCategory(companyId: number, category: string): Observable<any> {
    let url = `${this.baseResourceURI}/company-metrics/templates/${companyId}`;
    let params: any = {};
    params.category = category;
    let options = { ...this.options };
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<any>(url, options);
  }

  public importTemplateDataExcelFile(
    file: any,
    selectedCategory: 'FINANCIAL' | 'IMPACT_DATA' | 'OPERATING_METRICS',
    companyId,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/MetricTemplateInstance/${this.convertSelectedCategory(
      selectedCategory,
    )}/importTemplateData/${companyId}`;
    let formData: FormData = new FormData();
    formData.append('file', file, file.name);
    const req = new HttpRequest('POST', uri, formData, {
      withCredentials: true,
    });
    return this.httpClient.request(req);
  }

  convertSelectedCategory(enumFormat: 'FINANCIAL' | 'IMPACT_DATA' | 'OPERATING_METRICS'): string {
    switch (enumFormat) {
      case 'FINANCIAL':
        return 'financial';
      case 'IMPACT_DATA':
        return 'impactData';
      case 'OPERATING_METRICS':
        return 'operatingMetrics';
    }
  }

  exportMetricTemplateLayout(templates: Template[]) {
    let url = `${this.baseResourceURI}/metrics/exports/templates`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(url, templates, options);
  }

  public getRuleParameters(): Observable<any> {
    let url = `${this.baseResourceURI}/metrics-rules/parameters`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(url, options);
  }

  getMetricsCategories(): Observable<any> {
    let url = `${this.baseResourceURI}/metric-template-instances/metrics-categories`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(url, options);
  }

  resolveConflicts(resolutionDto: MetricResolutionDto): Observable<any> {
    let uri = `${this.baseResourceURI}/metric-template-instances/resolve-conflicts`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, resolutionDto, options);
  }

  public fetchFinancialsMetrics(filter): Observable<any> {
    let url = `${this.baseResourceURI}/metric-template-instances/financials-metrics`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(url, filter, options);
  }

  public getFilteredData(filter): Observable<any> {
    let uri = `${this.baseResourceURI}/financials-reporting`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, filter, options);
  }

  public checkExistMetricsTemplateInstancesAtEntry(templates: Template[], companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/company-metric-template-instances/${companyId}/check/exist-at-entry`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, templates, options);
  }

  getDeliverableTaskInstancesMetricsByTaskInstanceId = (taskId: number, category: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/tasks/instances/${taskId}`;
    let currentFilter = this.filter.getValue();
    let options = { ...this.options };
    let params: any = {};
    params.category = category;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post<any[]>(uri, currentFilter, options);
  };

  getEmptyMandatoryFieldsByTaskInstanceId = (taskId: number, category: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/tasks/instances/${taskId}/empty-mandatory-fields`;
    let currentFilter = this.filter.getValue();
    let options = { ...this.options };
    let params: any = {};
    params.category = category;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post<any[]>(uri, currentFilter, options);
  };

  setPeriodMark(request: {
    companyId: number;
    mark: 'AT_ENTRY' | 'AT_EXIT';
    identifier: string;
    revokeRequest: boolean;
  }) {
    let url = `${this.baseResourceURI}/metric-template-instances/period-mark`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(url, request, options);
  }

  addSpreadsheetIdentifier(companyId: any, selectedCategory: any, periodIdentifier: any) {
    let url = `${this.baseResourceURI}/spreadsheets/companies/${companyId}/identifiers`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.params = { category: selectedCategory };
    return this.httpClient.post<any>(url, periodIdentifier, options);
  }
  isIdentifierDisabled(companyId: number, identifier: string, category: string): Observable<any> {
    let url = `${this.baseResourceURI}/spreadsheets/companies/${companyId}/disabled-identifiers`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.params = { category, identifier };
    return this.httpClient.get<any>(url, options);
  }
  editSpreadsheetIdentifier(companyId: any, selectedCategory: any, periodIdentifier: any, oldIdentifier: any) {
    let url = `${this.baseResourceURI}/spreadsheets/companies/${companyId}/identifiers`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.params = { category: selectedCategory, oldIdentifier };
    return this.httpClient.put<any>(url, periodIdentifier, options);
  }

  public getDealMetricInfo(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deals/metric-info/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri + dealId, options);
  }

  public saveCompanyClosingDate(companyId: number, closingDate: any, closingDateDisabled: boolean): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/closing-date/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(
      uri + companyId,
      {
        closingDate,
        closingDateDisabled,
      },
      options,
    );
  }

  public isIdentifierHidden(identifier: string, companyId: number, category: string): Observable<any> {
    let url = `${this.baseResourceURI}/company-metrics/${companyId}/hide-metric-period`;
    let options = { ...this.options };
    let params: any = {};
    params.category = category;
    params.identifier = identifier;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<any>(url, options);
  }
  public analyseMetricsUsingAi(loadedMetrics: any, companyId: number): Observable<AiInsightDTO> {
    let url = `${this.baseResourceURI}/company-metrics/${companyId}/ai-insight`;
    const options = {
      headers: new HttpHeaders({
        'Content-Type': 'application/json',
      }),
      withCredentials: true,
    };
    return this.httpClient.post<AiInsightDTO>(url, loadedMetrics, options);
  }

  public enableDisableIdentifierByCompanyAndCategory(
    companyId: number,
    category: string,
    identifier: string,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/company-metrics/enable-disable-identifier/${companyId}`;

    let options = { ...this.options };
    options.withCredentials = true;
    options.params = { category, identifier };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, null, options);
  }
}
