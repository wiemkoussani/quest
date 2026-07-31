import { Observable } from 'rxjs';

export interface RuleServiceInterface {
  loadRulesByNameAndScope(pageNumber: number, pageSize: number, scope: string, partialName: string): Observable<any>;
}
