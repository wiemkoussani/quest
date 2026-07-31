import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { EventAPIProvider } from 'models-lib';
import { CommonCalendar } from '../models/CommonCalendar';

@Injectable()
export class GoogleCalendarService extends BaseHttpService {
  calendarOptions: BehaviorSubject<any[]> = new BehaviorSubject<any[]>([]);

  constructor(private http: HttpClient) {
    super('');
  }

  public getCalendars(): Observable<any> {
    let uri = `${this.baseResourceURI}/api-configuration/calendars`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.params = {};
    return this.http.get<Observable<any>>(uri, options);
  }
  public authorizeGoogleCalendar(): Observable<any> {
    let uri = `${this.baseResourceURI}/api-configuration/calendar`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.params = {};
    return this.http.get<Observable<any>>(uri, options);
  }
  public generateGoogleMeetLink(pickedConfiguraiton: any): Observable<any> {
    let uri = `${this.baseResourceURI}/api-configuration/generate-link`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.http.post<Observable<any>>(uri, pickedConfiguraiton, options);
  }
  public checkValidGoogleClient(): Observable<any> {
    let uri = `${this.baseResourceURI}/api-configuration/google-client-valid`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.params = {};
    return this.http.get<Observable<any>>(uri, options);
  }
  public getConfigurationsPrimaryCalendar(pickedConfiguraiton: any, code: string): Observable<any> {
    let uri = `${this.baseResourceURI}/api-configuration/primary-calendar`;
    let options = { ...this.options };
    if (code) {
      options.params = { code };
    }
    options.withCredentials = true;

    return this.http.post<Observable<any>>(uri, pickedConfiguraiton, options);
  }
}
