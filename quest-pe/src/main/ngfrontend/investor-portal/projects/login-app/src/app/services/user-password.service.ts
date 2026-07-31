import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { AppConstants } from '../config/AppConstants';
import { DefaultPassword } from '../models/default-password';
import { BaseHttpService } from '../../../../../src/app/shared/services/base-http.service';
import { ResetPassword } from '../models/reset-password';

@Injectable({
  providedIn: 'root',
})
export class UserPasswordService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public verifyEmail(email: string): Observable<any> {
    let uri = `${AppConstants.PWD_BASE_URL}/reset-password/inv-portal/check/mail-existence`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, email, options);
  }

  public sendResetPasswordUrl(email: string): Observable<any> {
    let uri = `${AppConstants.PWD_BASE_URL}/reset-password/inv-portal/send-url`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, email, options);
  }

  public resetFirstPassword(password: DefaultPassword): Observable<any> {
    let uri = `${AppConstants.PWD_BASE_URL}/reset-password/inv-portal/first`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, password, options);
  }

  public resetPassword(password: ResetPassword): Observable<any> {
    let uri = `${AppConstants.PWD_BASE_URL}/reset-password/inv-portal`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, password, options);
  }

  public checkIPTokenValidation(token): Observable<any> {
    let uri = `${AppConstants.PWD_BASE_URL}/reset-password/inv-portal/check/token-validation`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, token, options);
  }
}
