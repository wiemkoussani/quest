import { Injectable, NgZone } from '@angular/core';
import { Observable, Subscriber } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class EventSourceService {
  private eventSource: EventSource;

  /**
   * constructor
   * @param zone - we need to use zone while working with server-sent events
   * because it's an asynchronous operations which are run outside of change detection scope
   * and we need to notify Angular about changes related to SSE events
   */
  constructor(private zone: NgZone) {}

  /**
   * Method for creation of the EventSource instance
   * @param url - SSE server api path
   * @param options - configuration object for SSE
   */
  getEventSource(url: string): EventSource {
    return new EventSource(url, { withCredentials: true });
  }

  /**
   * Method for establishing connection and subscribing to events from SSE
   * @param url - SSE server api path
   * @param options - configuration object for SSE
   * @param eventNames - all event names except error (listens by default) you want to listen to
   */
  connectToServerSentEvents(url: string): Observable<string> {
    this.eventSource = this.getEventSource(url);

    return new Observable((subscriber: Subscriber<string>) => {
      this.eventSource.onmessage = (event) => {
        this.zone.run(() => {
          subscriber.next(event.data);
        });
      };
      this.eventSource.onerror = (error) => {
        this.zone.run(() => {
          subscriber.error(error); // Propagate error to the subscriber
        });
      };
    });
  }

  /**
   * Method for closing the connection
   */
  close(): void {
    if (!this.eventSource) {
      return;
    }

    this.eventSource.close();
    this.eventSource = null;
  }
}
