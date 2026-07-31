import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Metric } from '../models/metric';
import { MetricSection } from '../models/metric-section';
import { CatalogConfiguration } from '../models/catalog-configuration';

@Injectable({
  providedIn: 'root',
})
export class MetricService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  saveCatalog(catalogConfig: CatalogConfiguration): Observable<any> {
    let uri = `${this.baseResourceURI}/catalog/metrics`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, catalogConfig, options);
  }

  addCompanySpecificMetric(companyId: number, metricDto: any): Observable<any> {
    let uri = `${this.baseResourceURI}/catalog/metrics/companies/${companyId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, metricDto, options);
  }

  getFiltredCatalog(filterWord: string): Observable<any> {
    let uri = `${this.baseResourceURI}/catalog/metrics/filter`;
    let params: any = {};
    params.filterWord = filterWord;
    let options = { ...this.options };
    options.params = params;
    options.withCredentials = true;
    return this.http.get<any[]>(uri, options);
  }

  getMetricParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/metrics`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(uri, options);
  }
  getLastMetricDefinitionById(id: number): Observable<any> {
    let url = `${this.baseResourceURI}/catalog/metrics/definitions/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }
  public getSummaryMetricsByCompanyId(id: number, category: string): Observable<any> {
    let uri = `${this.baseResourceURI}/company-metric-template-instances/metrics-summary/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.params = { category };
    return this.http.get<Observable<any>>(uri, options);
  }
  calculateMetrics(companyId: number, category: string, template: string, templateInstanceId :number, submissionAtPeriodDto): Observable<any> {
    let uri = `${this.baseResourceURI}/metrics-values/${companyId}/${category}/${template}/memory`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.params = { templateInstanceId };
    return this.http.post<Observable<any>>(uri, submissionAtPeriodDto, options);
  }
}
