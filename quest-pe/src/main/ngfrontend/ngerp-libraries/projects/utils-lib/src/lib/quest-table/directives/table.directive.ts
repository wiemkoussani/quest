import { ChangeDetectorRef, Directive, EventEmitter, Inject, Input, OnDestroy, OnInit, Output } from '@angular/core';
import { noop, Observable, of, Subject, Subscription } from 'rxjs';
import { SortMeta } from 'primeng/api';
import { Table } from 'primeng/table';
import { catchError, filter, switchMap, takeUntil, tap } from 'rxjs/operators';
import { isNil, isUndefined } from 'lodash';

import { NgxSpinnerService } from 'ngx-spinner';
import { PageQuery, TableColumn, TableUtil, TableVisibilityPropertiesDto, TemplateDto } from 'models-lib';
import { Util } from 'window-lib';
import { CurrentSubscriptionServiceDestroyer } from '../components/table-column-editor-window/current-subscription-service-destroyer.service';
import { TranslatePipe } from '../../pipes/translate.pipe';

@Directive({
  selector: '[tableDirective]',
  exportAs: 'tableDirective',
  providers: [CurrentSubscriptionServiceDestroyer, TranslatePipe],
})
export class TableDirective implements OnInit, OnDestroy {
  @Input() tableUtil: TableUtil;
  @Output() onPageLoad: EventEmitter<any> = new EventEmitter<any>();
  @Output() onPage: EventEmitter<any> = new EventEmitter<any>();
  @Output() onEntityIndicatorsChange: EventEmitter<any> = new EventEmitter<any>();
  @Output() onTableColumnUpdate: EventEmitter<any> = new EventEmitter<any>();
  private entityIndicatorSubscription: Subscription | undefined;
  _tableColumns: TableColumn[] = [];

  get tableColumns(): TableColumn[] {
    return this._tableColumns;
  }

  set tableColumns(value: TableColumn[]) {
    if (this._tableColumns !== value) {
      this._tableColumns = value;
      this.onTableColumnUpdate.emit(this._tableColumns);
    }
  }

  initialPage: PageQuery = new PageQuery(1, 20, 0);
  currentPage: PageQuery = new PageQuery(1, 20, 0);
  sortField: string;
  sortOrder: number;
  groupByField: string;
  defaultSortOrder: number = 1;
  sortEventSource = new Subject<SortMeta | SortMeta[]>();
  groupByEventSource = new Subject<string>();
  searchTerm: string;
  rowGroupMetadata: any;
  totalRecords: number;
  sortedPage = [];
  totalRow: any;
  pageSize: number = 20;
  isGroupByClicked = false;
  isNoRecordVisible = false;
  name = '';
  isSpinnerLoading = false;
  public isErrorOccuring = false;
  visibilityConfig: TableVisibilityPropertiesDto = null;

  constructor(
    private destroyer: CurrentSubscriptionServiceDestroyer,
    @Inject('TranslatePipe') private tra: TranslatePipe,
    private spinner: NgxSpinnerService,
    public table: Table,
  ) {}

  ngOnInit(): void {
    this.getPage(this.initialPage)
      .pipe(takeUntil(this.destroyer.destroySubject))
      .subscribe((res) => {
        this.isNoRecordVisible = res.count == 0;
      });

    this.sortEventSource
      .asObservable()
      .pipe(
        takeUntil(this.destroyer.destroySubject),
        switchMap(() => this.getPage(this.currentPage)),
      )
      .subscribe();

    this.groupByEventSource
      .asObservable()
      .pipe(
        takeUntil(this.destroyer.destroySubject),
        filter((groupByField) => !isNil(groupByField)),
        switchMap(() => this.getPage(this.currentPage)),
      )
      .subscribe();

    this.table.onPage
      .pipe(
        takeUntil(this.destroyer.destroySubject),
        switchMap((paginator) => {
          this.currentPage = new PageQuery(this.getPageNumber(paginator.first), paginator.rows, paginator.first);
          return this.getPage(this.currentPage);
        }),
      )
      .subscribe();
    this.tableColumns = this.tableUtil.initializeColumns();
    this.calculateEntityIndicator(this.currentPage);
  }

  showSpinner() {
    this.isSpinnerLoading = true;
    this.spinner.show(this.name);
  }

  hideSpinner() {
    this.isSpinnerLoading = false;
    this.spinner.hide(this.name);
  }

  getPage(pageRequested: PageQuery): Observable<any> {
    this.showSpinner();
    pageRequested.setFields(this.sortField, this.sortOrder, this.groupByField, this.searchTerm);
    this.onPage.emit();
    return this.tableUtil
      .loadEntityPage(pageRequested)
      .pipe(
        takeUntil(this.destroyer.destroySubject),
        tap((result: any) => {
          //AlertAudit Related
          if (isUndefined(result.results)) {
            result.results = result;
          }
          this.sortedPage = isNil(this.sortOrder)
            ? this.sortPageAscByfield(result.results)
            : this.sortOrder == 1
            ? this.sortPageAscByfield(result.results)
            : this.sortPageDescByfield(result.results);
          this.totalRow = result.totals;
        }),
        tap((result: any) => {
          this.hideSpinner();
          this.isNoRecordVisible = result.count == 0;
          this.isErrorOccuring = false;
          this.onPageLoad.emit(result.results);
          this.totalRecords = result.count;
          this.setPage(this.sortedPage, pageRequested.first);
          this.updateRowGroupMetaData(
            pageRequested.first,
            result.results.length,
            this.tableUtil.fieldMapping.get(this.groupByField),
          );
        }),
      )
      .pipe(
        catchError((error) => {
          this.isErrorOccuring = true;
          this.hideSpinner();
          return of(`Bad Promise: ${error}`);
        }),
      );
  }

  setPage(data, index) {
    data.map((entry) => {
      this.table.value[index] = entry;
      index++;
    });
    if (this.table.value.length - 1 > index - 1) this.table.value.splice(index, this.table.value.length);
  }

  reloadPage = () => {
    this.getPage(this.currentPage).subscribe();
    this.calculateEntityIndicator(this.currentPage);
  };
  reloadTable = () => {
    this.getPage(this.initialPage)
      .pipe(
        takeUntil(this.destroyer.destroySubject),
        tap((_) => {
          this.table.first = 0;
          this.currentPage = new PageQuery(1, this.pageSize, 0);
        }),
      )
      .subscribe();
    this.calculateEntityIndicator(this.currentPage);
  };

  calculateEntityIndicator(pageRequested: PageQuery): Observable<any> {
    if (this.tableUtil.loadEntityTotalIndicators == undefined) {
      return;
    }
    //Emitting 'undefined' to catch it and simulate a loading
    this.onEntityIndicatorsChange.emit(undefined);

    pageRequested.setFields(this.sortField, this.sortOrder, this.groupByField, this.searchTerm);
    this.entityIndicatorSubscription = this.tableUtil
      .loadEntityTotalIndicators(pageRequested)
      .pipe(
        takeUntil(this.destroyer.destroySubject),
        tap((result: any) => {
          this.onEntityIndicatorsChange.emit(result);
        }),
      )
      .subscribe();
  }

  changePageSize = (pageSize) => {
    this.pageSize = pageSize.value;
    this.initialPage.pageSize = this.pageSize;
    this.table.rows = this.pageSize;
    this.getPage(this.initialPage)
      .pipe(
        takeUntil(this.destroyer.destroySubject),
        tap((_) => {
          this.table.first = 0;
          this.currentPage = new PageQuery(1, this.pageSize, 0);
        }),
      )
      .subscribe();
  };

  reloadColumns = () => {
    this.tableColumns = this.tableUtil.initializeColumns();
    this.reOrderColumns(this.groupByField);
  };

  getPageNumber(firstIndex): number {
    return firstIndex / this.pageSize + 1;
  }

  isSortedBy(field: string) {
    return this.sortField && this.sortField === field;
  }

  isGroupedBy(field: string) {
    return this.groupByField == field;
  }

  sort(sortField: string) {
    this.sortOrder = this.sortField === sortField ? this.sortOrder * -1 : this.defaultSortOrder;
    this.sortField = sortField;
    const sortMeta: SortMeta = { field: this.sortField, order: this.sortOrder };
    this.sortEventSource.next(sortMeta);
  }

  groupBy(groupByField: string) {
    this.groupByField = groupByField;
    this.groupByEventSource.next(groupByField);
  }

  updateRowGroupMetaData(first: number, pageLength: number, field: string) {
    this.rowGroupMetadata = {};
    if (this.table.value && field) {
      let dataMap: Map<any, number[]> = new Map<any, number[]>();
      /**
       * for each element in the current table
       */
      for (let i = first; i < first + pageLength; i++) {
        /**
         * the current ligne in the table
         */
        let rowData = this.table.value[i];

        let groupBy = this.getPath(rowData, field);

        if (i == first) {
          dataMap.set(groupBy, [i]);
        } else if (dataMap.has(groupBy)) {
          dataMap.get(groupBy).push(i);
        } else {
          dataMap.set(groupBy, [i]);
        }
      }
      let values = [];
      dataMap.forEach((value, key) => {
        value.map((index) => values.push(this.table.value[index]));
      });
      let j = first;
      values.map((res) => {
        this.table.value[j] = res;
        j++;
      });
      dataMap = new Map<any, number[]>();
      for (let i = first; i < first + pageLength; i++) {
        let rowData = this.table.value[i];
        let groupBy = this.getPath(rowData, field);
        if (i == first) {
          dataMap.set(groupBy, [i]);
        } else if (dataMap.has(groupBy)) {
          dataMap.get(groupBy).push(i);
        } else {
          dataMap.set(groupBy, [i]);
        }
      }
      dataMap.forEach((value, key) => {
        this.rowGroupMetadata[key] = { index: value[0], size: value.length };
      });
    }
  }

  sortPageAscByfield(page): any[] {
    let convertedPage: any[] = [];
    page.map((entry) => convertedPage.push(this.tableUtil.converter(entry)));
    let field = !isNil(this.groupByField) ? this.groupByField : this.sortField;
    convertedPage.sort((a: any, b: any) => {
      let aGroupBy = this.getPath(a, this.tableUtil.fieldMapping.get(field));
      let bGroupBy = this.getPath(b, this.tableUtil.fieldMapping.get(field));
      if (isNil(aGroupBy) && !isNil(bGroupBy)) return -1;
      if (isNil(bGroupBy) && !isNil(aGroupBy)) return 1;
      if (isNil(aGroupBy) && isNil(bGroupBy)) return 0;
      if (typeof aGroupBy == 'string') aGroupBy = aGroupBy.toLowerCase();
      if (typeof bGroupBy == 'string') bGroupBy = bGroupBy.toLowerCase();
      if (aGroupBy > bGroupBy) return 1;
      else if (aGroupBy < bGroupBy) return -1;
      return 0;
    });
    return convertedPage;
  }

  sortPageDescByfield(page): any[] {
    let convertedPage: any[] = [];
    page.map((entry) => convertedPage.push(this.tableUtil.converter(entry)));
    let field = !isNil(this.groupByField) ? this.groupByField : this.sortField;
    convertedPage.sort((a: any, b: any) => {
      let aGroupBy = this.getPath(a, this.tableUtil.fieldMapping.get(field));
      let bGroupBy = this.getPath(b, this.tableUtil.fieldMapping.get(field));
      if (isNil(aGroupBy) && !isNil(bGroupBy)) return 1;
      if (isNil(bGroupBy) && !isNil(aGroupBy)) return -1;
      if (isNil(aGroupBy) && isNil(bGroupBy)) return 0;
      if (typeof aGroupBy == 'string') aGroupBy = aGroupBy.toLowerCase();
      if (typeof bGroupBy == 'string') bGroupBy = bGroupBy.toLowerCase();
      if (aGroupBy > bGroupBy) return -1;
      else if (aGroupBy < bGroupBy) return 1;
      return 0;
    });
    return convertedPage;
  }

  getPath(rowData, field: string) {
    let path = rowData;
    if (!isNil(field)) field.split('.').map((part) => (!isNil(path) ? (path = path[part]) : noop()));
    if (Array.isArray(path)) {
      path = path[0];
    }
    if (path instanceof Date) return new Date(path).getTime();
    if (typeof path == 'object') {
      this.tableUtil.fieldMapping.forEach((value, key) => {
        if (value == field) key.split('.').map((part) => (!isNil(path) ? (path = path[part]) : noop()));
      });
    }
    return path;
  }

  reOrderColumns(field: string) {
    if (isUndefined(this.groupByField)) {
      this.tableColumns = this.tableUtil.initializeColumns();
      this.applyCurrentTableVisibilityPropertiesDto();
      this.isGroupByClicked = false;
    } else {
      this.isGroupByClicked = true;
      let groupByColumn: any = Util.copy(this.tableColumns[this.tableColumns.findIndex((col) => col.field == field)]);
      groupByColumn.toggledInvisible = true;
      this.tableColumns = this.tableUtil.initializeColumns();
      this.applyCurrentTableVisibilityPropertiesDto();
      this.tableColumns.splice(
        this.tableColumns.findIndex((col) => col.field == field),
        1,
      );
      this.tableColumns.unshift(groupByColumn);
    }
  }
  ngOnDestroy(): void {
    this.destroyer.cleanSubscription();
  }

  public applyTableVisibilityPropertiesDto(tableVisibilityPropertiesDto: TableVisibilityPropertiesDto | any) {
    this.visibilityConfig = tableVisibilityPropertiesDto;
    this.applyCurrentTableVisibilityPropertiesDto();
  }

  public applyCurrentTableVisibilityPropertiesDto() {
    if (this.visibilityConfig?.tableColumns == null) {
      return;
    }
    this.visibilityConfig.tableColumns.forEach((templateDto) => {
      let currentTableColumn = this.findTemplateInTableColumns(templateDto, this.tableColumns);
      if (currentTableColumn != null) {
        this.updateTableColumnVisibility(currentTableColumn, templateDto);
      }
    });
    this.reloadTable();
  }

  private findTemplateInTableColumns(templateDto: TemplateDto, tableColumns: TableColumn[]) {
    return tableColumns.find((tablecolumn) => {
      return templateDto.template === tablecolumn.template;
    });
  }

  private updateTableColumnVisibility = (tableColumn: TableColumn, templateDto: TemplateDto) => {
    if (tableColumn.clientVisible) {
      tableColumn.invisible = templateDto.invisible;
    }
  };
}
