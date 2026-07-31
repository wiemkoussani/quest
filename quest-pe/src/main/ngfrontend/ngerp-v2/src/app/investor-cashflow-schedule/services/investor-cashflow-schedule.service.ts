import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { InvestorCashflowFilter } from '../models/investor-cashflow-filter';
import { switchMap, tap } from 'rxjs/operators';
import { saveAs } from 'file-saver';
@Injectable({
  providedIn: 'root',
})
export class InvestorCashflowScheduleService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
    super('');
  }

  public getParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/cashflow-schedule`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public simulateInvestorCashflowSchedule(filter: InvestorCashflowFilter): Observable<any> {
    let uri = `${this.baseResourceURI}/cashflow-schedule/simulate`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, filter, options);
  }

  InvestorCashflowSchedule(filter: InvestorCashflowFilter) {
    let uri = `${this.baseResourceURI}/cashflow-schedule/export`;
    let options = { ...this.options };

    options.withCredentials = true;

    this.httpClient
      .post<Observable<any>>(uri, filter, options)
      .pipe(
        switchMap((document: any) => this.downloadDocument(document['id'])),
        tap((document) => {
          const data = new Blob([document], { type: 'application/octet-stream' });
          saveAs(data, 'investorCashflowSchedule.xlsx');
        }),
      )
      .subscribe();
  }

  downloadDocument(id: number): Observable<Blob> {
    let uri = `${this.baseResourceURI}/files/download/`;
    return this.httpClient.get(uri + id, {
      responseType: 'blob',
      headers: this.options,
      withCredentials: true,
    });
  }
}
