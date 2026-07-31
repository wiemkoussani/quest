import { Observable } from 'rxjs';

export interface ExternalCalendarsServiceInterface {
  getConfigurationsListPerProvider(provider: string): Observable<any>;
}
