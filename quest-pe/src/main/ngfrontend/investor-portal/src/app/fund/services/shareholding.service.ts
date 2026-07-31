import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../shared/services/base-http.service';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';

@Injectable()
export class ShareholdingService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public getFundShareholdingByFundId(fundId: number, page: number, itemsPerPage: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-shareholding/inv-portal/funds/${fundId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (page != null) {
      params.page = page;
    }
    if (itemsPerPage != null) {
      params.itemPerPage = itemsPerPage;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getFundShareholdingChartByFundId(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-shareholding/inv-portal/chart/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + id, options);
  }

  public exportFundShareholdingsByFund(id: number, searchTerm: string): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-shareholding/inv-portal/funds/export/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.searchTerm = searchTerm;
    options.params = params;
    return this.http.post(uri, null, options);
  }

  public downloadFile(fileId): Observable<any> {
    let uri = `${this.baseResourceURI}/files/download/`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.responseType = 'blob';
    return this.http.get<any>(uri + fileId, options);
  }
}
