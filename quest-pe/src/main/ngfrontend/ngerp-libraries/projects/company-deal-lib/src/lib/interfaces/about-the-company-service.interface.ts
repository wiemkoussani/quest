import { Company, CompanyDetails, DealCheckDto } from 'models-lib';
import { Observable } from 'rxjs';

export interface AboutTheCompanyServiceInterface {
  checkDealNameExistence(dealNameCheckDto: DealCheckDto): Observable<any>;
  injectMetricsComponent(metricsContainer, companyId);
  getCompany(dealId: number): Observable<any>;
  saveCompany(company: CompanyDetails, dealId: number): Observable<any>;
  addDeal(company, deal);
}
