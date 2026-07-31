export enum EventAPIProvider {
  GOOGLE = 'GOOGLE',
  MICROSOFT = 'MICROSOFT',
  ZOOM = 'ZOOM',
}

export class ExternalEvent {
  id: number;
  thirdPartyId: string;
  calendarId: string;
  eventAPIProvider: EventAPIProvider;
  subject: string;
  location: string;
  startDateTime: string;
  endDateTime: string;
  onlineMeetingURL: string;
  eventAttendees: string[];
  externalCalendarId:number;
}
