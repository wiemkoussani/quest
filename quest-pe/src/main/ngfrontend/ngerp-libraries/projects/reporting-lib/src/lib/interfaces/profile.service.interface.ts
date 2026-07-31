import { Observable } from 'rxjs';

export interface ProfileServiceInterface {
  getFundsPerformanceByInvestor(investorId?: number): Observable<any>;
  getFundsChartPerformance(cutOffDate: number, investorId?: number): Observable<any>;
}
