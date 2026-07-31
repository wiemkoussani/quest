import { Observable } from 'rxjs';

export interface FundServiceInterface {
  getCutOffDate(investorId?: number): Observable<any>;
}
