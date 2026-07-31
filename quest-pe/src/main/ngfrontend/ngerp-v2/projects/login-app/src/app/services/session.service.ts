import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { BaseHttpService } from '../../../../../src/app/utils/services/base-http.service';
import { AppConstants } from '../config/AppConstants';

@Injectable({
  providedIn: 'root',
})
export class SessionService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }
  public hasSession(): Observable<any> {
    let uri = `${AppConstants.PWD_BASE_URL}/session`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getOauthUri(): Observable<any> {
    let uri = `${AppConstants.PWD_BASE_URL}/session/oauth-uri`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
}
