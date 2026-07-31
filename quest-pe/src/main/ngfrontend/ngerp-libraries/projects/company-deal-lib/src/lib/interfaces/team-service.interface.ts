import { Observable } from 'rxjs';

export interface TeamServiceInterface {
  getDealTeamParametersByOffice(id: number): Observable<any>;
}
