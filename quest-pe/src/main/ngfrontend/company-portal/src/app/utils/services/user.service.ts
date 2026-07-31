import { Injectable } from '@angular/core';
import { BaseHttpService } from './base-http.service';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';

@Injectable({
  providedIn: 'root',
})
export class UserService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public getUser(): Observable<any> {
    let uri = `${this.baseResourceURI}/users/company-portal/current`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, this.options);
  }
}
