import { Injectable } from '@angular/core';
import { BaseHttpService } from './base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable, Subject } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class NotificationService extends BaseHttpService {
  public size: number;
  public msgSize: number;
  public user: any;
  constructor(private httpClient: HttpClient) {
    super('');
  }

  public getNotifications(): Observable<any> {
    let uri = `${this.baseResourceURI}/notifications/company-portal`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public deleteNotifications(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/notifications/company-portal/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete<Observable<any>>(uri, options);
  }

  public openQuestion(elt: any) {}

  public getUnseenNotificationsNumber(): Observable<any> {
    let uri = `${this.baseResourceURI}/notifications/company-portal/size`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }
}
