import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable()
export class TeamsCalendarService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public getCalendars(): Observable<any> {
    let uri = `${this.baseResourceURI}/calendars/teams`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.params = {};
    return this.http.get<Observable<any>>(uri, options);
  }
}
