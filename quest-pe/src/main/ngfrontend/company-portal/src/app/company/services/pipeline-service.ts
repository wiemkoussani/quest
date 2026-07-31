import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';

@Injectable({
  providedIn: 'root',
})
export class PipelineService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
    super('');
  }

  getAboutDealParameters(): Observable<any> {
    const uri = `${this.baseResourceURI}/parameters/deals`;
    const options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }
  getDealDetailsById(id: number): Observable<any> {
    const uri = `${this.baseResourceURI}/deal-details`;
    const options = { ...this.options };
    const params: any = {};
    params.id = id;

    options.withCredentials = true;
    options.params = params;
    return this.httpClient.get<any>(uri, options);
  }
  updateDeal(dealDetails): Observable<any> {
    const uri = `${this.baseResourceURI}/deal-details`;
    const options = { ...this.options };
    const params: any = {};
    params.id = dealDetails.id;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post(uri, dealDetails, options);
  }
}
