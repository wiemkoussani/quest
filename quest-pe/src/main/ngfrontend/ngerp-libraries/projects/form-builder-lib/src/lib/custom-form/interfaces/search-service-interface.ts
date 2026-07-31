import { SearchableEntityEnum } from 'utils-lib';
import { Observable } from 'rxjs';

export interface SearchServiceInterface {
  searchEntitiesByTypesAndName(word: string, types: SearchableEntityEnum[]): Observable<any>;
  getEntitiesByIds(ids: number[]): Observable<any>;
}
