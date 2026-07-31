import { Observable } from 'rxjs';

export interface SearchServiceInterface {
  searchCompaniesOtherCategoriesDealCategories(word: string): Observable<any>;
  foundFundsInvestorsOtherCompaniesContactsUsers(word: string): Observable<any>;
  foundTags(word: string): Observable<any>;
  getContacts(word: string): Observable<any>;
  searchUsers(word: string): Observable<any>;
  searchInvestorsCompaniesOtherCompanies(word: string): Observable<any>;
  searchCompanies(word: string): Observable<any>;
}
