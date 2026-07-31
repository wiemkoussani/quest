import { EventAPIProvider, ExternalEvent } from 'models-lib';

export class MicrosoftEvent extends ExternalEvent {
  calendarId: string;

  constructor() {
    super();
    this.eventAPIProvider = EventAPIProvider.MICROSOFT;
  }
}
