import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { BaseHttpService } from '../../utils/services/base-http.service';

@Injectable({
  providedIn: 'root',
})
export class ActiveSessionsService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public getAllActiveSessions(): Observable<any> {
    let uri = `${this.baseResourceURI}/user_session/all`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any[]>>(uri, options);
  }

  public getUserActiveSessions(username: string): Observable<any> {
    let uri = `${this.baseResourceURI}/user_session/username/${username}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any[]>>(uri, options);
  }

  logoutSession(id: number) {
    let uri = `${this.baseResourceURI}/user_session/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete<Observable<any[]>>(uri, options);
  }
}
