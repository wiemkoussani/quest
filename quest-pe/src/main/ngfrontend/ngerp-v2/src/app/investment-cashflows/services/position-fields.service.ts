import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class PositionFieldsService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  getCashflowPositionFieldsLinkByTransactionNature(transactionNatureId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/positionFields/config/transaction-nature/${transactionNatureId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any[]>(uri, options);
  }

  getAllPositionFields(): Observable<any> {
    let uri = `${this.baseResourceURI}/positionFields/config/all`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any[]>(uri, options);
  }
}
