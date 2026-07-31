import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { BaseHttpService } from '../../shared/services/base-http.service';

@Injectable({
  providedIn: 'root',
})
export class FundMeetingsService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
    super('');
  }

  public getFundMeetingsByFund(fundId: number, page: number, itemsPerPage: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-meetings/funds/${fundId}`;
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
    return this.httpClient.get<Observable<any>>(uri, options);
  }
}
