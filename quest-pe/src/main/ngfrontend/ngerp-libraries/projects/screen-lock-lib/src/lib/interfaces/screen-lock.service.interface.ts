import { Observable, Subject } from 'rxjs';

export interface ScreenLockServiceInterface {
  showScreenLockDialog: Subject<any>;
  validatePassword(password: string): Observable<boolean>;
  lockScreen(): Observable<any>;
}
