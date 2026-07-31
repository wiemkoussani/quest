import { Observable } from 'rxjs';
import { CompanySummary } from 'models-lib';

export interface CompanyServiceInterface {
  checkCompanyNameExistence(name: string): Observable<any>;
  checkCompanyShortNameExistence(shortName: string): Observable<any>;
  checkCompanyNameOrShortNameExistence(obj: any): Observable<any>;
  saveCompanySummary(companySummary: CompanySummary): Observable<any>;
  getCompany(id: number): Observable<any>;
  getCompanyAtSpecificRevision(id: number, revisionId: number): Observable<any>;
  updateCompany(company: any): Observable<any>;
  checkCompanyIdExistence(id: any): Observable<any>;
}
