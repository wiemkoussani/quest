import { Injectable } from '@angular/core';
import { BaseHttpService } from './base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable, Subject } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class ScreenLockService extends BaseHttpService {
  private screenLockSubject = new Subject<boolean>();
  showScreenLockDialog = this.screenLockSubject.asObservable();

  constructor(private http: HttpClient) {
    super('');
  }

  validatePassword(password: string) {
    let uri = `${this.baseResourceURI}/users/validate/password`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, password, options);
  }

  lockScreen() {
    let uri = `${this.baseResourceURI}/users/lock-screen`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, null, options);
  }

  triggerScreenLock() {
    this.screenLockSubject.next(true);
  }
}
