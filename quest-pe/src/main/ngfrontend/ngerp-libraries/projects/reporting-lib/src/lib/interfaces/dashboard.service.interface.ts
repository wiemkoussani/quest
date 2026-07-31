import { Observable } from 'rxjs';

export interface DashboardServiceInterface {
  getSectorPercentageByFundId(id: number): Observable<any>;
  getCountryRegionPercentageByFundId(id: number, investorId?: number): Observable<any>;
  getcountryOfOperationsPercentageByFundId(id: number): Observable<any>;
  getOverallSectorPercentage(investorId?: number): Observable<any>;
  getOverallCountryPercentage(investorId?: number): Observable<any>;
  getOverallCountryPercentageByCuttOffDate(investorId?: number): Observable<any>;
  exportCapitalAccount(investorId?: number): Observable<any>;
  getFundsPortfolio(
    page: number,
    date: number,
    lfcy: number,
    itemsPerPage: number,
    investorId?: number,
  ): Observable<any>;
  getMetricsByInvestor(investorId?: number): Observable<any>;
  downloadFile(fileId): Observable<any>;
}
