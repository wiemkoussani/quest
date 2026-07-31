import { EventAPIProvider, ExternalEvent } from 'models-lib';

export class ZoomEvent extends ExternalEvent {
  constructor() {
    super();
    this.eventAPIProvider = EventAPIProvider.ZOOM;
  }
}
