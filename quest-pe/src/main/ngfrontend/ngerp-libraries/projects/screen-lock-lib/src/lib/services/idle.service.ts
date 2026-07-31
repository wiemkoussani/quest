import { Inject, Injectable } from '@angular/core';
import { Subject } from 'rxjs';
import { NotificationServiceInterface } from '../interfaces/notification.service.interface';

@Injectable({
  providedIn: 'root',
})
export class IdleService {
  private idle$: Subject<boolean> = new Subject<boolean>();
  private idleTime: number;
  private idleTimer: any;
  private eventListeners: { event: string; handler: () => void }[] = [];

  constructor(@Inject('NotificationService') private notificationService: NotificationServiceInterface) {
    this.setupTimers();
  }

  setupTimers() {
    this.notificationService.userInactivityUpdate.subscribe(() => {
      this.cleanupEventListeners();
      this.initTimer();
    });
    this.initTimer();
  }

  private cleanupEventListeners() {
    this.eventListeners.forEach(({ event, handler }) => {
      document.removeEventListener(event, handler, true);
    });
    this.eventListeners = [];

    if (this.idleTimer) {
      clearTimeout(this.idleTimer);
    }
  }

  private initTimer() {
    this.idleTime = this.notificationService.user.lockScreenInactivityDuration * 1000;

    const resetTimer = () => {
      clearTimeout(this.idleTimer);
      this.idleTimer = setTimeout(() => {
        this.idle$.next(true);
      }, this.idleTime);
    };

    const events = ['mousedown', 'mousemove', 'keypress', 'scroll', 'touchstart'];

    events.forEach((event) => {
      const handler = () => resetTimer();
      this.eventListeners.push({ event, handler });
      document.addEventListener(event, handler, true);
    });

    resetTimer();
  }

  onIdle() {
    return this.idle$;
  }

  destroy() {
    this.cleanupEventListeners();
    this.idle$.complete();
  }
}
