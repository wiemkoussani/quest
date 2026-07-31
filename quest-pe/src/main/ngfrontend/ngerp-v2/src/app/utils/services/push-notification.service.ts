import { Injectable } from '@angular/core';
import { BaseHttpService } from './base-http.service';
import { SessionService } from './session.service';
import { ProcessInstanceService } from '../../pipeline/services/process-instance.service';
import { GoogleCalendarService } from 'src/app/external-event/services/google-calendar.service';
import { ParameterStorageService } from './parameter-storage.service';

@Injectable({
  providedIn: 'root',
})
export class PushNotificationService extends BaseHttpService {
  constructor(
    private sessionService: SessionService,
    private processInstanceService: ProcessInstanceService,
    private googleCalendarService: GoogleCalendarService,
    private parameterStorageService: ParameterStorageService,
  ) {
    super('');
  }

  public listen(eventHandler: (message: any) => void) {
    const uri = `${this.baseResourceURI}/push-notifications/listen`;

    // Create a new EventSource object, which establishes a server-sent events connection
    let source = new EventSource(uri);

    // Set up a timer to reconnect if the connection is lost after 21 seconds
    const timer = setTimeout(() => {
      source.close();
      this.listen(eventHandler);
    }, 60 * 1000);

    /* add new listener for each server events below*/
    source.addEventListener('newTask', (message: any) => {
      eventHandler(message);
    });
    source.addEventListener('Import Notification', (message: any) => {
      eventHandler(message);
    });
    source.addEventListener('Grant Import Notification', (message: any) => {
      eventHandler(message);
    });
    source.addEventListener('New Message', (message: any) => {
      eventHandler(message);
    });
    source.addEventListener('refreshProcess', (message: any) => {
      this.refreshProcessHandler(message);
    });
    source.addEventListener('refreshParameters', (message: any) => {
      this.refreshParametersHandler(message);
    });
    source.addEventListener('_heartbeat', (message: any) => {
      clearTimeout(timer);
    });
    source.addEventListener('onSessionEnd', (message: any) => {
      this.onSessionEndHandler(message);
    });
    source.addEventListener('AlertNotification', (message: any) => {
      eventHandler(message);
    });
    source.addEventListener('MonitoringAlert', (message: any) => {
      eventHandler(message);
    });
    source.addEventListener('ReminderNotification', (message: any) => {
      eventHandler(message);
    });
    source.addEventListener('NewMessage', (message: any) => {
      eventHandler(message);
    });
    source.addEventListener('NewCommentForum', (message: any) => {
      eventHandler(message);
    });
    source.addEventListener('NewUserMentionForum', (message: any) => {
      eventHandler(message);
    });
    source.addEventListener('NewUserMentionGroupChat', (message: any) => {
      eventHandler(message);
    });
    source.addEventListener('NewAddedMemberNotification', (message: any) => {
      eventHandler(message);
    });
    source.addEventListener('NewDeletedMemberNotification', (message: any) => {
      eventHandler(message);
    });
    source.addEventListener('NewDeleteMemberNotification', (message: any) => {
      eventHandler(message);
    });
    source.addEventListener('NewMessageDeleted', (message: any) => {
      eventHandler(message);
    });
    source.addEventListener('NewLeftMemberNotification', (message: any) => {
      eventHandler(message);
    });
    source.addEventListener('NewMemberNotification', (message: any) => {
      eventHandler(message);
    });
    source.addEventListener('newMessageReaction', (message: any) => {
      eventHandler(message);
    });
    source.addEventListener('NewTaskNotification', (message: any) => {
      eventHandler(message);
    });
    source.addEventListener('MailNotification', (message: any) => {
      eventHandler(message);
    });
    source.addEventListener('newGoogleAuth', (message: any) => {
      this.onSessionGoogleEndHandler(message);
    });
  }

  private refreshProcessHandler(message) {
    this.processInstanceService.emitRefreshProcess();
  }

  private refreshParametersHandler(message) {
    this.parameterStorageService.updateParameters();
  }

  private onSessionEndHandler(message: any) {
    this.sessionService.hasSession().subscribe(
      () => {},
      () => {
        window.location.href = `${message.data}`;
      },
    );
  }
  private onSessionGoogleEndHandler(message: any) {
    this.googleCalendarService.getCalendars().subscribe((res) => {
      // this.googleCalendarService.calendarOptions=res;
      this.googleCalendarService.calendarOptions.next(res);
    });
  }
}
