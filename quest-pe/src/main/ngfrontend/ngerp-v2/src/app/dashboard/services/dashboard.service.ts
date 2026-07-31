import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable()
export class DashboardService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
    super('');
  }

  getDashboardData() {
    let uri = `${this.baseResourceURI}/dashboards`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }
}
