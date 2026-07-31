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
    const uri = `${this.baseResourceURI}/push-notifications/investor-portal/listen`;

    // Create a new EventSource object, which establishes a server-sent events connection
    let source = new EventSource(uri);

    // Set up a timer to reconnect if the connection is lost after 21 seconds
    const timer = setTimeout(() => {
      source.close();
      this.listen(eventHandler);
    }, 21 * 1000);

    /* add new listener for each server events below*/
    source.addEventListener('NewMessage', (message: any) => {
      eventHandler(message);
    });
    source.addEventListener('NewMessageDeleted', (message: any) => {
      eventHandler(message);
    });
    source.addEventListener('newMessageReaction', (message: any) => {
      eventHandler(message);
    });
  }
}
