import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { BaseHttpService } from '../../utils/services/base-http.service';

@Injectable()
export class ProfileService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public getFundsPerformanceByInvestor(investorId?: number): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/performance/${investorId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getFundsChartPerformance(cutOffDate: number, investorId?: number): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/performance/chart/${investorId}`;
    let params: any = {};
    let options = { ...this.options };
    if (cutOffDate != null) {
      params.date = cutOffDate;
    }
    options.params = params;
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
}
