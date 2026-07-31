import { EventAPIProvider, ExternalEvent } from 'models-lib';

export class GoogleEvent extends ExternalEvent {
  emailReminderMinutes?: number;
  popReminderMinutes?: number;

  constructor() {
    super();
    this.eventAPIProvider = EventAPIProvider.GOOGLE;
  }
}
