import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { HttpClient, HttpParams } from '@angular/common/http';
import { BaseHttpService } from '../../shared/services/base-http.service';

@Injectable()
export class HomeService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public getGlobalSearchResults(searchWord: string): Observable<any> {
    let uri = `${this.baseResourceURI}/global-searches/investor-portal-search`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.http.get<Observable<any>>(`${uri}?isPartial=false&word=${searchWord}`, options);
  }

  public logout(): Observable<any> {
    let uri = `${this.baseResourceURI}../../../inv-portal/auth/logout-ws`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
}
