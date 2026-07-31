import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class MailInjector {
  userId: BehaviorSubject<number> = new BehaviorSubject<number>(-1);
  constructor() {}
  getUserId() {
    return this.userId.asObservable();
  }
  setUserId(userId: number) {
    console.log(userId);

    this.userId.next(userId);
  }
  userType: BehaviorSubject<string> = new BehaviorSubject<string>('');
  getUserType() {
    return this.userType.asObservable();
  }
  setUserType(userType: string) {
    this.userType.next(userType);
  }
}
