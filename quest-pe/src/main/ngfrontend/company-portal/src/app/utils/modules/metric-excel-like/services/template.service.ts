import { Injectable } from '@angular/core';
import { HttpClient, HttpRequest } from '@angular/common/http';
import { noop, Observable } from 'rxjs';
import { Template } from '../models/template';
import { DeliverableTask } from '../models/deliverable-task';
import { TemplateRepresentationDto } from '../models/template-representation-dto';
import { isNil } from 'lodash';
import { BaseHttpService } from '../../../services/base-http.service';

@Injectable({
  providedIn: 'root',
})
export class TemplateService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }
  public getTemplatePage(page: number, itemPerPage: number): Observable<any> {
    let uri = `${this.baseResourceURI}/templates/templatesPage`;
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
    return this.http.get<any>(uri, options);
  }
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
    let uri = `${this.baseResourceURI}/templates/${templateId}/lastTemplateInstance`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  public saveTemplateData(templateId: number, submission: string): Observable<any> {
    let uri = `${this.baseResourceURI}/templates/${templateId}/data`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, submission, options);
  }
  public getLastTemplateDataByTemplateId(templateId: number): Observable<any> {
    let url = `${this.baseResourceURI}/templates/${templateId}/lastData`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }

  public getTasksParameters(): Observable<any> {
    let url = `${this.baseResourceURI}/tasks/parameters`;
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
    let url = `${this.baseResourceURI}/tasks/deleteTask/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete<any>(url, options);
  }

  getAllTemplates(): Observable<any> {
    let url = `${this.baseResourceURI}/templates/allTemplates`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }

  getLastTemplateInstance(templateId: number): Observable<any> {
    let url = `${this.baseResourceURI}/templates/${templateId}/lastTemplateInstance`;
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

  public importMetricsFromExcelFile(file: any, selectedCategory: string): Observable<any> {
    let uri = `${this.baseResourceURI}/MetricTemplateInstance/importMetrics/${selectedCategory}`;
    let formData: FormData = new FormData();
    formData.append('file', file, file.name);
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
  public loadCrossFormulaPage = (pageRequested: any): Observable<any> => {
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

  getCrossFormulaValue(req: any): Observable<any> {
    let url = `${this.baseResourceURI}/templates/cross-formula/identifiers/values`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(url, req, options);
  }
}
