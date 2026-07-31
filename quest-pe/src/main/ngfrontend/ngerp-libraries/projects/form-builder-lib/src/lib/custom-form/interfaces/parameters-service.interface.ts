import { Observable } from 'rxjs';

export interface ParametersServiceInterface {
  getAllOverViewFields(destinationStatusId: number): Observable<any>;
}
