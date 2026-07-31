import { Injectable } from '@angular/core';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { DefaultPassword } from '../models/default-password';
import { ResetPassword } from '../models/reset-password';
import { AppConstants } from '../config/AppConstants';

@Injectable({
  providedIn: 'root',
})
export class UserPasswordService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public verifyEmail(email: string): Observable<any> {
    let uri = `${AppConstants.PWD_BASE_URL}/reset-password/check/mail-existence`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, email, options);
  }

  public sendResetPasswordUrl(email: string): Observable<any> {
    let uri = `${AppConstants.PWD_BASE_URL}/reset-password/send-url`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, email, options);
  }

  public resetFirstPassword(password: DefaultPassword): Observable<any> {
    let uri = `${AppConstants.PWD_BASE_URL}/reset-password/first`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, password, options);
  }

  public resetPassword(password: ResetPassword): Observable<any> {
    let uri = `${AppConstants.PWD_BASE_URL}/reset-password`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, password, options);
  }

  public getPasswordPolicySettings(): Observable<any> {
    let uri = `${AppConstants.PWD_BASE_URL}/reset-password/password-policy/settings`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  isUserPasswordExpired(login: string): Observable<any> {
    let uri = `${AppConstants.PWD_BASE_URL}/reset-password/check/password-expiration/${login}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
}
