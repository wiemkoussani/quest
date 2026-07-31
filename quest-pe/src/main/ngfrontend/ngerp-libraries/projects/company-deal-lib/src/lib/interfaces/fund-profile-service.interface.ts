import { Observable } from 'rxjs';

export interface FundProfileServiceInterface {
  getFundsByUserFundTeamBelong(ids: number[]): Observable<any>;
}
