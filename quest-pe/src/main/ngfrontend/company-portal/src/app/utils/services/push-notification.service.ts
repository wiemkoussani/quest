import { Injectable } from '@angular/core';
import { BaseHttpService } from './base-http.service';

@Injectable({
  providedIn: 'root',
})
export class PushNotificationService extends BaseHttpService {
  constructor() {
    super('');
  }

  public listen(eventHandler: (message: any) => void) {
    const uri = `${this.baseResourceURI}/push-notifications/company-portal/listen`;
    let source = new EventSource(uri);
    const timer = setTimeout(() => {
      source.close();
      this.listen(eventHandler);
    }, 21 * 1000);
    source.addEventListener('validatedOpportunity', (message: any) => {
      eventHandler(message);
    });
    source.addEventListener('rejectedOpportunity', (message: any) => {
      eventHandler(message);
    });
    source.addEventListener('newTask', (message: any) => {
      eventHandler(message);
    });
    source.addEventListener('rejectedTask', (message: any) => {
      eventHandler(message);
    });
    source.addEventListener('_heartbeat', (message: any) => {
      clearTimeout(timer);
    });
  }
}
