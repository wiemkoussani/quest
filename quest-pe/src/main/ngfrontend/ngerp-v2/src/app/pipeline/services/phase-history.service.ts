import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class PhaseHistoryService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  getDealHistory(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deals/history/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + dealId, options);
  }

  getDealWorkflowDetails(dealId: number, validated: boolean): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-workflows/details/`;
    let options = { ...this.options };
    const params: any = {};
    params.validated = validated;
    options.params = params;
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + dealId, options);
  }
}
