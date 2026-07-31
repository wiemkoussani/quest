import { Directive } from '@angular/core';
import { SearchService } from '../services/search.service';
import { Observable, Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { SelectItemGroup } from 'primeng/api';
import { CustomSearchEntityEnum } from '../models/SearchableEntityEnum';

@Directive({
  selector: '[search-directive]',
  exportAs: 'searchDirective',
})
export class SearchDirective {
  searchResults: any[] = [];
  groupedSearchResult: SelectItemGroup[] = [];
  summaryGroupedSearchResult: SelectItemGroup[] = [];

  protected unsubscribe: Subject<void> = new Subject<void>();

  constructor(private searchService: SearchService) {}

  syncSearch(searchWord, searchArray, searchField, transform?: (any) => any) {
    this.unsubscribe.next();
    this.searchResults = [];

    searchArray.forEach((o) => {
      if (searchField.includes('.')) {
        // Access nested property using split('.')
        let nestedFields = searchField.split('.');
        let nestedValue = o;
        for (let field of nestedFields) {
          nestedValue = nestedValue[field];
          if (!nestedValue) {
            break;
          }
        }

        // Check if nested property contains the search word
        if (
          nestedValue &&
          this.normalizeString(nestedValue.toLowerCase()).includes(this.normalizeString(searchWord.query.toLowerCase()))
        ) {
          // Apply transform if provided
          if (transform) {
            o = transform(o);
          }
          // Add the object to search results
          this.searchResults.push(o);
        }
      } else {
        // Directly access the property if it's not nested
        let fieldValue = o[searchField];
        if (
          fieldValue &&
          this.normalizeString(fieldValue.toLowerCase()).includes(this.normalizeString(searchWord.query.toLowerCase()))
        ) {
          // Apply transform if provided
          if (transform) {
            o = transform(o);
          }
          // Add the object to search results
          this.searchResults.push(o);
        }
      }
    });
  }

  normalizeString(str: string): string {
    return str
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .toLowerCase();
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

  asyncSearch(
    searchWord,
    searchObservable: (word: string) => Observable<any>,
    transform?: (any) => any,
    alwaysIncludeItems?: any[],
    convertResults?: (any) => any,
  ) {
    this.unsubscribe.next();
    this.searchService
      .search(searchWord.query.toLowerCase(), searchObservable)
      .pipe(takeUntil(this.unsubscribe))
      .subscribe((res) => {
        this.searchResults = [];
        if (alwaysIncludeItems && alwaysIncludeItems.length > 0) {
          alwaysIncludeItems.forEach((item) => {
            this.searchResults.push(item);
          });
        }
        res.map((o) => {
          if (transform) {
            o = transform(o);
          }
          this.searchResults.push(o);
        });
        if (convertResults) {
          let searchResults = [...convertResults(this.searchResults)];
          this.searchResults = [...searchResults];
        }
      });
  }

  asyncGroupedSearch(
    searchWord,
    searchObservable: (word: string, entityEnum: CustomSearchEntityEnum[]) => Observable<any>,
    types,
    transform?: (any) => any,
  ) {
    this.unsubscribe.next();
    if (searchWord?.query == '') {
      return null;
    }
    this.searchService
      .searchByType(searchWord.query.toLowerCase(), types, (word, types) => searchObservable(word, types))
      .pipe(takeUntil(this.unsubscribe))
      .subscribe((res) => {
        const typeMap = {};
        const summaryTypeMap = {};
        this.groupedSearchResult = [];
        this.summaryGroupedSearchResult = [];
        const searchableEntities = getIntersection(types, Object.keys(CustomSearchEntityEnum));
        for (const entity of searchableEntities) {
          const label = entity;
          const item = {
            label,
            items: [],
          };
          summaryTypeMap[entity] = cloneObject(item);
          typeMap[entity] = cloneObject(item);
        }
        res.map((o) => {
          if (transform) {
            o = transform(o);
          }
          const type = o.type;
          if (summaryTypeMap[type].items.length < 2) {
            summaryTypeMap[type].items.push({ ...o });
          }
          typeMap[type].items.push({
            ...o,
          });
        });

        this.summaryGroupedSearchResult = Object.values(summaryTypeMap);
        this.groupedSearchResult = Object.values(typeMap);

        this.summaryGroupedSearchResult = this.summaryGroupedSearchResult.filter((item) => item.items.length > 0);
        this.groupedSearchResult = this.groupedSearchResult.filter((item) => item.items.length > 0);
      });
  }
}

function cloneObject(obj) {
  return JSON.parse(JSON.stringify(obj));
}

function getIntersection<T>(array1: T[], array2: T[]): T[] {
  return array1.filter((item) => array2.includes(item));
}
