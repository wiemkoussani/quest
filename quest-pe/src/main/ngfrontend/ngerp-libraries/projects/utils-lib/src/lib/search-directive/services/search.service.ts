import { CustomSearchEntityEnum } from '../models/SearchableEntityEnum';
import { Observable } from 'rxjs';

export class SearchService {
  search(word: string, searchObservable: (word: string) => Observable<any>): Observable<any> {
    return searchObservable(word);
  }

  searchByType(
    word: string,
    types: CustomSearchEntityEnum[],
    searchObservable: (word: string, types: CustomSearchEntityEnum[]) => Observable<any>,
  ): Observable<any> {
    return searchObservable(word, types);
  }
}
