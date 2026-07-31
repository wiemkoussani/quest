import { Injectable } from '@angular/core';
import { BaseHttpService } from './base-http.service';
import { DefaultPassword } from '../models/default-password';
import { Observable } from 'rxjs';
import { AppConstants } from '../config/AppConstants';
import { HttpClient } from '@angular/common/http';
import { ResetPassword } from '../models/reset-password';

@Injectable({
  providedIn: 'root',
})
export class UserPasswordService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
    super('');
  }

  public resetFirstPassword(password: DefaultPassword): Observable<any> {
    const uri = `${AppConstants.PWD_BASE_URL}/reset-password/company-portal/first`;
    const options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, password, options);
  }

  public verifyEmail(email: string): Observable<any> {
    const uri = `${AppConstants.PWD_BASE_URL}/reset-password/company-portal/check/mail-existence`;
    const options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, email, options);
  }

  public sendResetPasswordUrl(email: string): Observable<any> {
    const uri = `${AppConstants.PWD_BASE_URL}/reset-password/company-portal/send-url`;
    const options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, email, options);
  }

  public checkCPTokenValidation(token): Observable<any> {
    const uri = `${AppConstants.PWD_BASE_URL}/reset-password/company-portal/check/token-validation`;
    const options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, token, options);
  }

  public resetPassword(password: ResetPassword): Observable<any> {
    const uri = `${AppConstants.PWD_BASE_URL}/reset-password/company-portal`;
    const options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, password, options);
  }
}
