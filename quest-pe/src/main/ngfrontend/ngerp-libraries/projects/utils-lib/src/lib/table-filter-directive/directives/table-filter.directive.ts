import { Directive, ElementRef, HostListener, Input, OnDestroy, OnInit } from '@angular/core';
import { FilterService } from '../services/filter.service';
import { isNil } from 'lodash';
import { TableFilterConfig } from 'models-lib';
import { noop } from 'rxjs';

@Directive({
  selector: '[TableFilter]',
})
export class TableFilterDirective implements OnInit, OnDestroy {
  // @Input('configuration') configuration: TableFilterConfig;
  _configuration: TableFilterConfig;
  filterWord: string;
  totalRecords: number = 0;

  @Input() set configuration(val) {
    this._configuration = val;
  }

  constructor(private el: ElementRef, private filterService: FilterService) {}

  ngOnInit() {
    this.onPageSubscription();
    this._configuration.tableObservable.subscribe((tbl) => {
      this._configuration.table = tbl;
      this.onPageSubscription();
    });
  }

  @HostListener('input', ['$event'])
  testInputValidation(event: any) {
    this.filterWord = event.target.value;
    this.filterDataPage(event.target.value);
  }

  filterDataPage(word: string) {
    this.totalRecords = this._configuration.table.totalRecords;
    word.length != 0 ? this.filterPage(word) : this.resetPage();
  }

  filterPage(word: string) {
    let resultCollection: any[] =
      this._configuration.table.first != 0
        ? this._configuration.collection.slice(0, this._configuration.table.first)
        : [];
    let filteredObjects: any[] = this.filterService.filter(
      this._configuration.collection,
      this._configuration.filterFields,
      word.toLowerCase(),
    );
    filteredObjects.map((entry) => {
      resultCollection.push(entry);
    });
    this._configuration.table.value = resultCollection;
    this._configuration.table.totalRecords = this.totalRecords;
    this._configuration.tableValuesObservable.next(resultCollection);
  }

  resetPage() {
    this._configuration.table.value = this._configuration.collection;
    this._configuration.table.totalRecords = this.totalRecords;
    this._configuration.tableValuesObservable.next(this._configuration.collection);
  }

  resetCollection() {
    if (!isNil(this.filterWord)) {
      this.el.nativeElement.value = '';
      this._configuration.table.value = this._configuration.collection;
      this._configuration.table.totalRecords = this.totalRecords;
    }
  }

  onPageSubscription() {
    !isNil(this._configuration.table)
      ? this._configuration.table.onPage.subscribe(() => this.resetCollection())
      : noop();
  }

  ngOnDestroy() {
    if (this._configuration != undefined) {
      !isNil(this._configuration.table) ? this._configuration.table.onPage.unsubscribe() : noop();
      this._configuration.tableObservable.unsubscribe();
    }
  }
}
