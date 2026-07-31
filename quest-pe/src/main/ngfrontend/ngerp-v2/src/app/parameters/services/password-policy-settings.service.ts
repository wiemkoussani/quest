import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class PasswordPolicySettingsService extends BaseHttpService {
  passwordPolicySettingsURI = `${this.baseResourceURI}/password-policy/settings`;

  constructor(private http: HttpClient) {
    super('');
  }

  public getPasswordPolicySettings(): Observable<any> {
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(this.passwordPolicySettingsURI, options);
  }

  public savePasswordPolicySettings(passwordPolicySettings): Observable<any> {
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(this.passwordPolicySettingsURI, passwordPolicySettings, options);
  }
}
