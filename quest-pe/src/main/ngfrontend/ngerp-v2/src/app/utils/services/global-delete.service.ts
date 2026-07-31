import { Injectable } from '@angular/core';
import { BaseHttpService } from './base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable, Subject } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class GlobalDeleteService extends BaseHttpService {
  private updateNotification = new Subject<number>();

  constructor(private httpClient: HttpClient) {
    super('');
  }

  sendUpdateNotification(entityId: number) {
    this.updateNotification.next(entityId);
  }

  getUpdateNotification() {
    return this.updateNotification.asObservable();
  }
}
