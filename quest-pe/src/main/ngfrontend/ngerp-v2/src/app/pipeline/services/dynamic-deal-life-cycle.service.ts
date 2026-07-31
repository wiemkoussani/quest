import { EventEmitter, Injectable, Output } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class DynamicDealLifeCycleService extends BaseHttpService {
  @Output() taskIsSubmitted: EventEmitter<any> = new EventEmitter();
  constructor(private http: HttpClient) {
    super('');
  }

  submitStatusModificationRequest(dealId: number, requestedStatusId: number, checklistData: any): Observable<any> {
    let uri = `${this.baseResourceURI}/status/modification-requests/${dealId}/${requestedStatusId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    console.log(checklistData);
    return this.http.post<Observable<any>>(uri, checklistData, options);
  }
}
