import { Observable } from 'rxjs';
import { DealCheckDto } from 'models-lib';

export interface DealServiceInterface {
  checkFollowOnInvestment(dealNameCheckDto: DealCheckDto): Observable<any>;

  getSnapshotFilterParameters(): Observable<any>;

  getDealTeamParmaters(): Observable<any>;

  getDealTeamParametersByWorkflow(workflowId: number): Observable<any>;

  getCompanyAndDealParameters(): Observable<any>;

  saveRelatedDeal(dealId: number, deal: any): Observable<any>;

  saveNewCompanyAndDeal(companyAndDeal): Observable<any>;

  checkDealNameExistence(dealNameCheckDto: DealCheckDto): Observable<any>;

  getDealSourceParameters(): Observable<any>;

  saveDealSource(dealId: number, dealSource: any): Observable<any>;

  validateOpportunity(newDeal: any): Observable<any>;

  getRejectedDealOpportunityByRejectedCompany(companyId: number): Observable<any>;
}
