import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class DashboardCompanyService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }
  getDashboardCompanies(itemPerPage: number, page: number, param: number): Observable<any> {
    let uri = `${this.baseResourceURI}/portfolios/dashboard-company`;
    let options = { ...this.options };
    let params: any = {};

    if (itemPerPage !== null) {
      params.itemPerPage = itemPerPage;
    }
    if (page !== null) {
      params.page = page;
    }
    if (param != null) params.param = param;

    options.params = params;
    options.withCredentials = true;
    return this.http.get<any[]>(uri, options);
  }

  public downloadFile(fileId): Observable<any> {
    let uri = `${this.baseResourceURI}/files/download/`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.responseType = 'blob';
    return this.http.get<any>(uri + fileId, options);
  }
}
