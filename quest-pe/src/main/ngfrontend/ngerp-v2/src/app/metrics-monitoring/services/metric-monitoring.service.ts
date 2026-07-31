import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { switchMap, tap } from 'rxjs/operators';
import { saveAs } from 'file-saver';

@Injectable({
  providedIn: 'root',
})
export class MetricMonitoringService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
    super('');
  }

  applyAggregation(aggregationRequest: any): Observable<any> {
    let uri = `${this.baseResourceURI}/metrics-monitoring`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, aggregationRequest, options);
  }

  exportTable(aggregationRequest: any) {
    let uri = `${this.baseResourceURI}/metrics-monitoring/export`;
    let options = { ...this.options };
    options.withCredentials = true;

    this.httpClient
      .post<Observable<any>>(uri, aggregationRequest, options)
      .pipe(
        switchMap((document: any) => this.downloadDocument(document['id'])),
        tap((document) => {
          const data = new Blob([document], { type: 'application/octet-stream' });
          saveAs(data, 'metricsMonitoring.xlsx');
        }),
      )
      .subscribe();
  }

  downloadDocument(id: number): Observable<Blob> {
    let uri = `${this.baseResourceURI}/files/download/`;
    return this.httpClient.get(uri + id, {
      responseType: 'blob',
      headers: this.options,
      withCredentials: true,
    });
  }

  static isMetricsEquals(metric1: any, metric2: any): boolean {
    return (
      metric1.template == metric2.template &&
      metric1.templateInstanceId == metric2.templateInstanceId &&
      metric1.key == metric2.key &&
      metric1.label == metric2.label
    );
  }

  static isIn(metric: any, metricList: any[]): boolean {
    for (let i = 0; i < metricList.length; i++) {
      if (MetricMonitoringService.isMetricsEquals(metricList[i], metric.data)) {
        return true;
      }
    }
    return false;
  }
}
