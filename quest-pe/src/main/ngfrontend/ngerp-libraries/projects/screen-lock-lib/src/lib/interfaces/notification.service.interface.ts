import { Subject } from 'rxjs';

export interface NotificationServiceInterface {
  userInactivityUpdate: Subject<any>;
  user: any;
}
