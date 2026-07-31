import { Observable } from 'rxjs';

export interface DealCompanyOverviewServiceInterface {
  checkDealVisibility(dealId: number): Observable<any>;
  getCompanykeyDateParameters(): Observable<any>;
  getIcApprovalInstrumentTypes(): Observable<any>;
  getOverview(dealId: number): Observable<any>;
  getMainTermsParams(): Observable<any>;
  getAboutCompanyFields(): Observable<any>;
  getAboutDealCompanyFields(id): Observable<any>;
}
