import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { BaseHttpService } from './base-http.service';

@Injectable({
  providedIn: 'root',
})
export class SessionService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public hasSession(): Observable<any> {
    let uri = `${this.baseResourceURI}/session`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
}
