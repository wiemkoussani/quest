import { Component, OnDestroy, OnInit, ViewChild } from '@angular/core';
import { Table } from 'primeng/table';
import { PageQuery } from '../../../models/PageQuery';
import { TemplateInstanceMatching } from '../../../models/TemplateInstanceMatching';
import { switchMap, tap } from 'rxjs/operators';
import { Observable } from 'rxjs';
import { SubSink } from 'subsink';
import { TemplateMatchingService } from '../../../services/template-matching.service';
import { WindowService, WindowConfigService, DynamicWindowComponent } from 'window-lib';
import { TemplateMatcherComponent } from '../template-matcher/template-matcher.component';
import { LARGE } from 'utils-lib';

@Component({
  selector: 'app-template-matching-list',
  templateUrl: './template-matching-list.component.html',
  styleUrls: ['./template-matching-list.component.css'],
})
export class TemplateMatchingListComponent implements OnInit, OnDestroy {
  @ViewChild('table', { static: true }) table: Table;
  initialPage: PageQuery = new PageQuery(1, 20, 0);
  currentPage: PageQuery = new PageQuery(1, 20, 0);
  matchingList: TemplateInstanceMatching[] = [];
  totalRecords: Number;
  subs = new SubSink();

  constructor(
    private matchingService: TemplateMatchingService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
  ) {}

  ngOnInit() {
    this.loadMatchingPage(this.initialPage).subscribe();

    this.subs.sink = this.table.onPage
      .pipe(
        switchMap((paginator) => {
          this.currentPage = new PageQuery(this.getPageNumber(paginator.first), paginator.rows, paginator.first);
          return this.loadMatchingPage(this.currentPage);
        }),
      )
      .subscribe();
  }

  loadMatchingPage(pageRequested: PageQuery): Observable<any> {
    return this.matchingService.getMatchingPage(pageRequested).pipe(
      tap((result) => {
        this.totalRecords = result['count'];
        this.setPage(result['results'], pageRequested.first);
      }),
    );
  }

  setPage(data, index) {
    data.map((metric) => {
      this.matchingList[index] = metric;
      index++;
    });
  }

  getPageNumber(firstIndex: number): number {
    return firstIndex / 20 + 1;
  }

  addMatching() {
    this.windowService
      .openWindowDeprecated(
        TemplateMatcherComponent,
        null,
        this.windowConfigService.createConfig(LARGE, `New Template Matching`),
      )
      .then((window: DynamicWindowComponent) => {
        window.onDataChange.subscribe();
      });
  }

  editMatching(matching) {}

  deleteMetric(id: number) {}

  ngOnDestroy(): void {}
}
