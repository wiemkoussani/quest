import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class LoginService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
    super('');
  }

  loginEmailSender(email: string, password: string, domain: string): Observable<boolean> {
    let uri = `${this.baseResourceURI}/outlook/mails/login-sender`;
    let params = new HttpParams();
    params = params.append('email', email);
    params = params.append('password', encodeURIComponent(password));
    params = params.append('domain', domain);
    return this.httpClient.post<boolean>(uri, params);
  }

  getEmailSender(): Observable<any> {
    let uri = `${this.baseResourceURI}/outlook/mails/it-system-sender`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }

  getAIUserSender(email: string): Observable<any> {
    let uri = `${this.baseResourceURI}/outlook/mails/sender`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, email, options);
  }

  getAllDomains(): Observable<any> {
    let uri = `${this.baseResourceURI}/outlook/mails/configurations`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }
}
