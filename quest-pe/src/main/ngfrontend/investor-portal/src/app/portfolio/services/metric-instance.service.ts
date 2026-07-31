import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BaseHttpService } from '../../shared/services/base-http.service';
import { BehaviorSubject, Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class MetricInstanceService extends BaseHttpService {
  filter: BehaviorSubject<MetricFilter | null> = new BehaviorSubject<MetricFilter | null>(new MetricFilter());

  constructor(private http: HttpClient) {
    super('');
  }
  getMetricsCategories(): Observable<any> {
    let url = `${this.baseResourceURI}/metric-template-instances/metrics-categories`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }
  getMetricRulesByCompany(companyId: number, category: string): Observable<any> {
    let url = `${this.baseResourceURI}/metrics-rules/companies/${companyId}`;
    let options = { ...this.options };
    let params: any = {};
    params.category = category;
    options.params = params;
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }
  getMetricsByCompany = (companyId: number, category: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/company-metrics/inv-portal/${companyId}`;
    let currentFilter = this.filter.getValue();
    let options = { ...this.options };
    let params: any = {};
    params.category = category;
    options.params = params;
    options.withCredentials = true;
    return this.http.post<any[]>(uri, currentFilter, options);
  };
  updateMetricFormula(metricValue: any): Observable<any> {
    let uri = `${this.baseResourceURI}/metrics-values/metric-formula`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, metricValue, options);
  }
  getEntryMetricsByCompany = (companyId: number, category: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/company-metrics/investor-portal/${companyId}/entry`;
    let currentFilter = this.filter.getValue();
    let options = { ...this.options };
    let params: any = {};
    params.category = category;
    options.params = params;

    options.withCredentials = true;
    return this.http.post<any[]>(uri, currentFilter, options);
  };
  getMetricParams(companyId: number, category: string): Observable<any> {
    let uri = `${this.baseResourceURI}/company-metrics/${companyId}/parameters`;
    let options = { ...this.options };
    let params: any = {};
    params.category = category;
    options.params = params;
    options.withCredentials = true;
    return this.http.get(uri, options);
  }
  getEntryMetricParams(companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/company-metrics/${companyId}/entry-parameters`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }
  public getScenariosVisibility(): Observable<any> {
    let url = `${this.baseResourceURI}/investors/scenarios-visibility`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }
}
class MetricFilter {
  templates: any[];
  scenario: any[];
  years: number[];
  periodicity: any[];
  yearsObj: any[];
  periodicityObj: any[];

  constructor() {
    this.templates = [];
    this.scenario = [];
    this.years = [];
    this.periodicity = [];
    this.yearsObj = [];
    this.periodicityObj = [];
  }
}
