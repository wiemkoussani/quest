import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CompanyMetricResponsible } from '../models/company-metric-responsible';

@Injectable({
  providedIn: 'root',
})
export class CompanyMetricService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
    super('');
  }

  getResponsibles(companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/company-metrics/responsibles/${companyId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  }

  saveResponsibles(companyId: number, companyMetricResponsibleList: CompanyMetricResponsible[]): Observable<any> {
    let uri = `${this.baseResourceURI}/company-metrics/responsibles/${companyId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, companyMetricResponsibleList, options);
  }
}
