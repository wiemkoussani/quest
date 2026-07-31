import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { TranslateService } from '@ngx-translate/core';
import { EconomicPerformance } from '../models/EconomicPerformance';

@Injectable({
  providedIn: 'root',
})
export class EconomicPerformanceService extends BaseHttpService {
  uri = `${this.baseResourceURI}/grant/grants/economic-performance`;

  constructor(private httpClient: HttpClient, private translate: TranslateService) {
    super('');
  }
  public getEconomicPerformanceById(id: number): Observable<any> {
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<EconomicPerformance>>(`${this.uri}/${id}`, options);
  }
}
