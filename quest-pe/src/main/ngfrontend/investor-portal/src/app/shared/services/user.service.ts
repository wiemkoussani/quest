import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { ResultWrapper } from '../../shared/models/result-wrapper.model';
import { User } from '../../shared/models/user';
import { BaseHttpService } from './base-http.service';
import { Observable } from 'rxjs';

@Injectable()
export class UserService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public getUsers() {
    let uri = `${this.baseResourceURI}/userList`;
    return this.http.get<ResultWrapper<User>>(uri);
  }

  public getNotifCount() {
    let uri = `${this.baseResourceURI}/notifications/inv-portal/size`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Number>(uri, options);
  }

  public getUser(): Observable<any> {
    let uri = `${this.baseResourceURI}/users/inv-portal`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, this.options);
  }

  public getRelatedInvestor(): Observable<any> {
    let uri = `${this.baseResourceURI}/users/inv-portal/investors/related`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, this.options);
  }

  public getActiveInvestor(): Observable<any> {
    let uri = `${this.baseResourceURI}/users/inv-portal/investors/active`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, this.options);
  }

  public saveActiveInvestor(investor): Observable<any> {
    let uri = `${this.baseResourceURI}/users/inv-portal/investors/active`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, investor, this.options);
  }

  public checkUniqueInvestor(): Observable<any> {
    let uri = `${this.baseResourceURI}/users/inv-portal/investors/check/unique-investor`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, this.options);
  }

  public updateUser(user): Observable<any> {
    let uri = `${this.baseResourceURI}/users/inv-portal`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.put<Observable<any>>(uri, user, this.options);
  }

  public validateUsername(username): Observable<any> {
    let uri = `${this.baseResourceURI}/users/inv-portal/check/name`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, username, this.options);
  }

  public validateMail(email): Observable<any> {
    let uri = `${this.baseResourceURI}/users/inv-portal/check/mail`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, email, this.options);
  }

  public resetPassword(passwordDto): Observable<any> {
    let uri = `${this.baseResourceURI}/users/inv-portal/reset-password`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.put<Observable<any>>(uri, passwordDto, this.options);
  }
}
