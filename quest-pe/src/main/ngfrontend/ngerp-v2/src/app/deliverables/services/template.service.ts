import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient, HttpRequest } from '@angular/common/http';
import { noop, Observable } from 'rxjs';
import { Template } from '../models/template';
import { DeliverableTask } from '../models/deliverable-task';
import { TemplateRepresentationDto } from '../models/template-representation-dto';
import { ComponentIdentifierForVisibilityEnum, PageQuery } from 'models-lib';
import { isNil } from 'lodash';
import { FormElementSchema } from '../models/form-schema';
import { MetricFilter } from '../models/metric-filter';
import { TemplateGroup } from '../models/template-group';
import { PageRequest } from '../../utils/models/page-request';
import { TemplateAffectationRule } from '../models/template-affectation-rule';
import { TableConfig } from '../../crm-contact/crm-contacts.config';
import { QTableConfig } from '../QTableConfig';
import { FeatureToggleService } from '../../utils/services/feature-toggle.service';
import { TableColumnEditorBackendService } from '../../table/services/table-column-editor-backend.service';

@Injectable({
  providedIn: 'root',
})
export class TemplateService extends BaseHttpService {
  private tableColumnEditorType = ComponentIdentifierForVisibilityEnum.DELIVERABLE_METRICS;

  constructor(
    private http: HttpClient,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    public featureToggleService: FeatureToggleService,
  ) {
    super('');
  }
  getTemplatePage = (requestedPage: PageQuery) => {
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    let uri = `${this.baseResourceURI}/templates/page`;
    !isNil(requestedPage.sortField) ? (params.sortField = requestedPage.sortField) : noop();
    if (!isNil(requestedPage.sortOrder)) {
      params.order = requestedPage.sortOrder == 1 ? 'ASC' : 'DESC';
    }
    !isNil(requestedPage.groupByField) ? (params.groupByField = requestedPage.groupByField) : noop();
    !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();
    options.params = params;
    options.withCredentials = true;
    return this.http.get<any>(uri, options);
    // let uri = `${this.baseResourceURI}/templates/page`;
    // let options = { ...this.options };
    // let params: any = {};
    // if (itemPerPage !== null) {
    //   params.itemPerPage = itemPerPage;
    // }
    // if (page !== null) {
    //   params.page = page;
    // }
    // params.order = 'DESC';
    // options.params = params;
    // options.withCredentials = true;
    // return this.http.get<any>(uri, options);
  };

  getTemplateTableColumns = () => {
    let tableColumns = QTableConfig.getTemplateTableColumns(this.featureToggleService);
    return this.tableColumnEditorBackendService.getTableColumnsDynamically(this.tableColumnEditorType, tableColumns);
  };

  public saveTemplate(templateReq: Template): Observable<any> {
    let uri = `${this.baseResourceURI}/templates`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, templateReq, options);
  }
  public updateTemplate(templateId: number, template: Template): Observable<any> {
    let uri = `${this.baseResourceURI}/templates/${templateId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.put<Observable<any>>(uri, template, options);
  }
  public cloneTemplate(templateReq: Template): Observable<any> {
    let uri = `${this.baseResourceURI}/templates/clone`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, templateReq, options);
  }
  public chackDuplicateName(templateName: string): Observable<any> {
    let uri = `${this.baseResourceURI}/templates/validate/template-name`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, templateName, options);
  }
  public saveTemplateRepresentation(templateId: number, dto: TemplateRepresentationDto): Observable<any> {
    let uri = `${this.baseResourceURI}/templates/${templateId}/representation`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, dto, options);
  }
  public getLastTemplateInstanceByTemplateId(templateId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/templates/instances/${templateId}/last`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getTasksParameters(): Observable<any> {
    let url = `${this.baseResourceURI}/parameters/tasks`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }

  public getAllDeliverableTasks(): Observable<any> {
    let url = `${this.baseResourceURI}/tasks`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }

  public saveTask(task: DeliverableTask): Observable<any> {
    let url = `${this.baseResourceURI}/tasks`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(url, task, options);
  }

  public deleteTask(id: number) {
    let url = `${this.baseResourceURI}/tasks/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete<any>(url, options);
  }

  getAllTemplates(): Observable<any> {
    let url = `${this.baseResourceURI}/templates`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }

  getTemplatesByCategory(category: string): Observable<any> {
    let url = `${this.baseResourceURI}/templates/${category}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }

  getLastTemplateInstance(templateId: number): Observable<any> {
    let url = `${this.baseResourceURI}/templates/instances/${templateId}/last`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }

  getTemplateInstanceById(templateInstanceId: number): Observable<any> {
    let url = `${this.baseResourceURI}/templates/instances/${templateInstanceId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }

  getDecimalParameters(): Observable<any> {
    let url = `${this.baseResourceURI}/parameters/decimal-metrics`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }
  downloadFile(fileId): Observable<any> {
    let uri = `${this.baseResourceURI}/files/download/`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.responseType = 'blob';
    return this.http.get<any>(uri + fileId, options);
  }
  public exportSchema(templateId: number) {
    let uri = `${this.baseResourceURI}/templates/export/template-schema/${templateId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, {}, options);
  }
  public importTemplateDataExcelFile(
    file: any,
    selectedCategory: 'FINANCIAL' | 'IMPACT_DATA' | 'OPERATING_METRICS',
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/templates/import/template-data/${this.convertSelectedCategory(
      selectedCategory,
    )}`;
    let formData: FormData = new FormData();
    formData.append('file', file, file.name);
    const req = new HttpRequest('POST', uri, formData, {
      withCredentials: true,
    });
    return this.http.request(req);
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

  public importMetricsFromExcelFile(file: any, selectedCategory: string, filter: MetricFilter): Observable<any> {
    let uri = `${this.baseResourceURI}/metrics/imports/${selectedCategory}`;

    let formData: FormData = new FormData();
    formData.append('file', file, file.name);
    if (!isNil(filter)) {
      const data = JSON.stringify(filter);
      formData.append('filter', data);
    }
    const req = new HttpRequest('POST', uri, formData, {
      withCredentials: true,
    });
    return this.http.request(req);
  }

  public verifyRelatedMetricTemplateInstance(templateId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/templates/instances/verify/related-metric-template-instance/${templateId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(uri, options);
  }

  public deleteTemplate(templateId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/templates/${templateId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete(uri, options);
  }
  getAllTemplateMetrics(): Observable<any> {
    let url = `${this.baseResourceURI}/templates/metrics`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }

  getMetricsByTemplate(template: any): Observable<any> {
    let uri = `${this.baseResourceURI}/templates/instances/${template.id}/decimal-metrics`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(uri, options);
  }
  public saveCrossFormula(crossFormula: any): Observable<any> {
    let uri = `${this.baseResourceURI}/templates/cross-formula`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, crossFormula, options);
  }
  public loadCrossFormulaPage = (pageRequested: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/templates/cross-formula/page`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    params.itemPerPage = pageRequested.pageSize;
    params.page = pageRequested.pageNumber;

    !isNil(pageRequested.sortField) ? (params.sortField = pageRequested.sortField) : noop();
    if (!isNil(pageRequested.sortOrder)) {
      params.order = pageRequested.sortOrder == 1 ? 'ASC' : 'DESC';
    }
    !isNil(pageRequested.groupByField) ? (params.groupByField = pageRequested.groupByField) : noop();
    !isNil(pageRequested.searchTerm) ? (params.searchTerm = pageRequested.searchTerm) : noop();
    options.params = params;
    return this.http.get<any>(uri, options);
  };
  public removeCrossFormula(crossFormulaId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/templates/cross-formula/${crossFormulaId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete(uri, options);
  }
  getCrossFormulaById(crossFormulaId: number): Observable<any> {
    let url = `${this.baseResourceURI}/templates/cross-formula/${crossFormulaId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }
  public getCrossFormulaByIdentifier(identifier: string): Observable<any> {
    let url = `${this.baseResourceURI}/templates/cross-formula/identifiers`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(url, identifier, options);
  }
  public getCrossFormulaList(): Observable<any> {
    let url = `${this.baseResourceURI}/templates/cross-formula`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }
  getCrossFormulaValue(req: any): Observable<any> {
    let url = `${this.baseResourceURI}/templates/cross-formula/identifiers/values`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(url, req, options);
  }

  public addGroupToTemplateByTemplateName(request: { template: String; group: String }): Observable<any> {
    let uri = `${this.baseResourceURI}/templates/groups/sheet`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, request, options);
  }

  public addMetricToTemplateFromExcelLike(request: {
    metricsSchema: any[];
    templateGroupPair: { template: String; group: String };
  }): Observable<any> {
    request.metricsSchema = request.metricsSchema.map((value) => JSON.stringify(value));
    let uri = `${this.baseResourceURI}/templates/metrics/sheet`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, request, options);
  }

  deleteSpecificMetric(specificMetric: { template: any; key: any }): Observable<any> {
    let uri = `${this.baseResourceURI}/templates/metrics/specifics`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, specificMetric, options);
  }

  public saveTemplateGroup(templateGroup: TemplateGroup): Observable<any> {
    let uri = `${this.baseResourceURI}/templates/groups`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, templateGroup, options);
  }

  public updateTemplateGroup(templateGroup: TemplateGroup): Observable<any> {
    let uri = `${this.baseResourceURI}/templates/groups/${templateGroup.id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.put<Observable<any>>(uri, templateGroup, options);
  }

  public getGroupsPage(page: PageRequest, categoryLabel: string): Observable<any> {
    let uri = `${this.baseResourceURI}/templates/groups/page`;
    let options = { ...this.options };
    let params: any = {};
    if (page.pageNumber !== null) {
      params.page = page.pageNumber;
    }
    if (page.pageSize !== null) {
      params.itemPerPage = page.pageSize;
    }
    params.categoryLabel = categoryLabel;
    options.params = params;
    options.withCredentials = true;
    return this.http.get<any>(uri, options);
  }

  public deleteGroup(id: number) {
    let url = `${this.baseResourceURI}/templates/groups/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete<any>(url, options);
  }
  public getTemplateAffectationParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/template-affectations`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  public getTemplateAffectationRules(category: string): Observable<any> {
    let uri = `${this.baseResourceURI}/templates/affectations/rules`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.params = { category };
    return this.http.get<Observable<any>>(uri, options);
  }
  public getTemplateDefaultRules(category: string): Observable<any> {
    let uri = `${this.baseResourceURI}/templates/affectations/default`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.params = { category };
    return this.http.get<Observable<any>>(uri, options);
  }
  public saveTemplateAffectationRules(rules: any, category: string): Observable<any> {
    let uri = `${this.baseResourceURI}/templates/affectations/rules`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.params = { category };
    return this.http.post<Observable<any>>(uri, rules, options);
  }

  deleteTemplateAffectationRules(id: number) {
    let url = `${this.baseResourceURI}/templates/affectations/rules/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete<any>(url, options);
  }
}
