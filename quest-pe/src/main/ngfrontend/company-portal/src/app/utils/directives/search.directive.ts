import { Directive, NgModule } from '@angular/core';
import { SearchService } from '../services/search.service';
import { Observable, Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';

@Directive({
  selector: '[search-directive]',
  exportAs: 'searchDirective',
})
export class SearchDirective {
  searchResults: any[] = [];
  protected unsubscribe: Subject<void> = new Subject<void>();

  constructor(private searchService: SearchService) {}

  syncSearch(searchWord, searchArray, searchField, transform?: (any) => any) {
    this.unsubscribe.next();
    this.searchResults = [];
    if (transform) searchArray.map((o) => transform(o));
    searchArray
      .filter((o) => o[searchField].toLowerCase().includes(searchWord.query.toLowerCase()))
      .map((o) => {
        this.searchResults.push(o);
      });
  }

  simpleSyncSearch(searchWord, searchArray, transform?: (any) => any) {
    this.unsubscribe.next();
    this.searchResults = [];
    if (transform) searchArray.map((o) => transform(o));
    searchArray
      .filter((o) => o.toLowerCase().includes(searchWord.query.toLowerCase()))
      .map((o) => {
        this.searchResults.push(o);
      });
  }

  asyncSearch(searchWord, searchObservable: (word: string) => Observable<any>, transform?: (any) => any) {
    this.unsubscribe.next();
    this.searchService
      .search(searchWord.query.toLowerCase(), searchObservable)
      .pipe(takeUntil(this.unsubscribe))
      .subscribe((res) => {
        this.searchResults = [];
        res.map((o) => {
          if (transform) {
            o = transform(o);
          }
          this.searchResults.push(o);
        });
      });
  }
}

@NgModule({
  declarations: [SearchDirective],
  providers: [SearchService],
  exports: [SearchDirective],
})
export class SearchDirectiveModule {}
