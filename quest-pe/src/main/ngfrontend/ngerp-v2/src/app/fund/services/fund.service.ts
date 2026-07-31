import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable()
export class FundService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  /* ------Fund------ */

  public getCutOffDate(investorId?: number): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/cut-off-date/${investorId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }
}
