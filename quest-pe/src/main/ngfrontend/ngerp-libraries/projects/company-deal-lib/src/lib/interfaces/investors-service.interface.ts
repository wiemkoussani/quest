import { Observable } from 'rxjs';

export interface InvestorsServiceInterface {
  checkInvestorNameExistence(shortName: string): Observable<any>;
}
