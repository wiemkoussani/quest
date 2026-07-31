import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { UserManagement } from 'models-lib';

@Injectable()
export class ProfileService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }
  public getUser(): Observable<any> {
    let uri = `${this.baseResourceURI}/users/profiles`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  public postUser(user: UserManagement): Observable<any> {
    let uri = `${this.baseResourceURI}/users/profiles`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.put<Observable<any>>(uri, user, options);
  }
  public putResetPassword(password: any): Observable<any> {
    let uri = `${this.baseResourceURI}/users/reset-password`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.put<Observable<any>>(uri, password, options);
  }
}
