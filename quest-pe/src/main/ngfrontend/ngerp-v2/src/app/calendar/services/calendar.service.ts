import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { BaseHttpService } from '../../utils/services/base-http.service';

@Injectable()
export class CalendarService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }
  public getEvents(startDate: string, endDate: string): Observable<any> {
    let uri = `${this.baseResourceURI}/calendars`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (startDate != null) {
      params.startDate = startDate;
    }
    if (endDate != null) {
      params.endDate = endDate;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getFundRaisingEvents(startDate: string, endDate: string): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-raisings/events/calendar`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (startDate != null) {
      params.startDate = startDate;
    }
    if (endDate != null) {
      params.endDate = endDate;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getEventAlerts(start: string, end: string): Observable<any> {
    let uri = `${this.baseResourceURI}/alerts/event/calendar`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.startDate = start;
    params.endDate = end;
    options.params = params;
    return this.http.get<any>(uri, options);
  }

  public getEventAlertsByRelatedTo(start: string, end: string, relatedToList: any[]): Observable<any> {
    let uri = `${this.baseResourceURI}/alerts/event/calendar/relatedTo`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.startDate = start;
    params.endDate = end;
    options.params = params;
    return this.http.post<any>(uri, relatedToList, options);
  }

  public getEventReceivables(start: string, end: string): Observable<any> {
    let uri = `${this.baseResourceURI}/receivables/event/calendar`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.startDate = start;
    params.endDate = end;
    options.params = params;
    return this.http.get<any>(uri, options);
  }

  public getEventTasks(start: string, end: string): Observable<any> {
    let uri = `${this.baseResourceURI}/tasks/event/calendar`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.startDate = start;
    params.endDate = end;
    options.params = params;
    return this.http.get<any>(uri, options);
  }

  public getWorkEvent(start: string, end: string, id): Observable<any> {
    let uri = `${this.baseResourceURI}/works/`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (start != null) {
      params.startDate = start;
    }
    if (end != null) {
      params.endDate = end;
    }
    options.params = params;
    return this.http.get<any>(uri + id, options);
  }
}
