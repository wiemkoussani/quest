import { Injectable } from '@angular/core';
import { PageQuery } from '../models/PageQuery';
import { BehaviorSubject, Observable } from 'rxjs';
import { HttpClient, HttpRequest } from '@angular/common/http';
import { MetricTemplateInstance } from '../models/MetricTemplateInstance';
import { MetricValue } from '../models/metric-value';
import { MetricConfiguration } from '../models/metric-configuration';
import { MetricFilter } from '../models/metric-filter';
import { MetricIdentifiers } from '../models/metric-identifiers';
import { isNil } from 'lodash';
import { MetricRule } from '../models/metric-rule';
import { Template } from '../models/template';
import { BaseHttpService } from '../../../services/base-http.service';

@Injectable({
  providedIn: 'root',
})
export class MetricInstanceService extends BaseHttpService {
  filter: BehaviorSubject<MetricFilter | null> = new BehaviorSubject<MetricFilter | null>(new MetricFilter());

  constructor(private httpClient: HttpClient) {
    super('');
  }

  getMetricsPage(requestedPage: PageQuery, category: string): Observable<any> {
    let uri = `${this.baseResourceURI}/MetricTemplateInstance/MetricTemplateInstancePage`;
    let options = { ...this.options };
    let params: any = {};
    params.category = category;
    params.page = requestedPage.pageNumber;
    params.itemsPerPage = requestedPage.pageSize;
    options.params = params;
    return this.httpClient.get<any[]>(uri, options);
  }

  getMetricsPageByCompany(
    companyId: number,
    requestedPage: PageQuery,
    category: string,
    entryField?: boolean,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/MetricTemplateInstance/MetricTemplateInstancePageByCompany/`;
    let options = { ...this.options };
    let params: any = {};
    if (!isNil(entryField)) params.entryField = entryField;
    if (!isNil(category)) params.category = category;
    params.page = requestedPage.pageNumber;
    params.itemsPerPage = requestedPage.pageSize;
    options.params = params;
    return this.httpClient.get<any>(uri + companyId, options);
  }

  saveMetricInstance(metricInstance): Observable<any> {
    let uri = `${this.baseResourceURI}/MetricTemplateInstance`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, metricInstance, options);
  }

  updateMetricInstance(metricInstanceId: number, metricInstance: MetricTemplateInstance): Observable<any> {
    let uri = `${this.baseResourceURI}/MetricTemplateInstance/${metricInstanceId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.put(uri, metricInstance, options);
  }

  deleteMetric(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/MetricTemplateInstance/deleteMetric/${id}`;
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
  saveMetricUnit(metricValue: MetricValue): Observable<any> {
    let uri = `${this.baseResourceURI}'/metrics-values/metric-unit`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, metricValue, options);
  }

  saveMetricConfigIdentifiers(companyId: number, dto: MetricIdentifiers): Observable<any> {
    let uri = `${this.baseResourceURI}/MetricTemplateInstance/metricConfiguration/${companyId}/identifiers`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, dto, options);
  }

  saveMetricConfigIdentifiersSet(companyId: number, category: string, dtos: MetricIdentifiers[]): Observable<any> {
    let uri = `${this.baseResourceURI}/MetricTemplateInstance/metricConfiguration/${companyId}/identifiersSet`;
    let options = { ...this.options };
    let params: any = {};
    params.category = category;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post(uri, dtos, options);
  }

  saveMetricConfiguration(companyId: number, config: MetricConfiguration): Observable<any> {
    let uri = `${this.baseResourceURI}/MetricTemplateInstance/metricConfiguration/${companyId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, config, options);
  }

  saveEntryMetricConfiguration(companyId: number, config: MetricConfiguration): Observable<any> {
    let uri = `${this.baseResourceURI}/MetricTemplateInstance/entryMetricConfiguration/${companyId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, config, options);
  }

  getCompanyMetricConfiguration(companyId: number, category: string): Observable<any> {
    let uri = `${this.baseResourceURI}/MetricTemplateInstance/metricConfiguration/${companyId}`;
    let options = { ...this.options };
    let params: any = {};
    params.category = category;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  }

  getCompanyEntryMetricConfiguration(companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/MetricTemplateInstance/entryMetricConfiguration/${companyId}`;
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

  getMetricsByCompany = (companyId: number, category: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/company-metrics/company-portal/${companyId}`;
    let currentFilter = this.filter.getValue();
    let options = { ...this.options };
    let params: any = {};
    params.category = category;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post<any[]>(uri, currentFilter, options);
  };

  getEntryMetricsByCompany = (companyId: number, category: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/company-metrics/company-portal/${companyId}/entry`;
    let currentFilter = this.filter.getValue();
    let options = { ...this.options };
    let params: any = {};
    params.category = category;
    options.params = params;

    options.withCredentials = true;
    return this.httpClient.post<any[]>(uri, currentFilter, options);
  };

  verifyExistIdentifier(companyId: number, identifier: string, category: string): Observable<any> {
    let uri = `${this.baseResourceURI}/MetricTemplateInstance/verifyExistIdentifier/${companyId}`;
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

  checkExistMetricTemplateInstance(metricInstance: MetricTemplateInstance): Observable<any> {
    let url = `${this.baseResourceURI}/MetricTemplateInstance/checkExistMetricTemplateInstance`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(url, metricInstance, options);
  }
  saveMetricRule(rule: MetricRule): Observable<any> {
    let uri = `${this.baseResourceURI}/MetricTemplateInstance/saveMetricRule`;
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
    let url = `${this.baseResourceURI}/company-metrics/identifiers/${companyId}`;
    let options = { ...this.options };
    let params: any = {};
    params.category = category;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<any>(url, options);
  }

  deleteMetricPeriod(companyId: number, category: string, identifier: MetricIdentifiers): Observable<any> {
    let url = `${this.baseResourceURI}/metric-template-instances/${companyId}`;
    let options = { ...this.options };
    let params: any = {};
    params.category = category;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post<any>(url, identifier, options);
  }

  downloadFile(id: number): Observable<Blob> {
    let uri = `${this.baseResourceURI}/files/download/`;
    return this.httpClient.get(uri + id, {
      responseType: 'blob',
      headers: this.options,
      withCredentials: true,
    });
  }

  exportTemplateExcel(companyId: number, category: string) {
    let url = `${this.baseResourceURI}/metrics/exports/${category}/templates/${companyId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(url, options);
  }

  public importTemplateDataExcelFile(
    file: any,
    selectedCategory: 'FINANCIAL' | 'IMPACT_DATA' | 'OPERATING_METRICS',
    companyId,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/metrics/imports/${this.convertSelectedCategory(selectedCategory)}/${companyId}`;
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

  resolveConflicts(resolutionDto: any): Observable<any> {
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
    let uri = `${this.baseResourceURI}/financialsReporting`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, filter, options);
  }
  public checkExistMetricsTemplateInstancesAtEntry(templates: Template[], companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/company-metric-template-instances/${companyId}/check-exist-at-entry/`;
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
    let uri = `${this.baseResourceURI}/tasks/instances/${taskId}`;
    let currentFilter = this.filter.getValue();
    let options = { ...this.options };
    let params: any = {};
    params.category = category;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post<any[]>(uri, currentFilter, options);
  };
}
