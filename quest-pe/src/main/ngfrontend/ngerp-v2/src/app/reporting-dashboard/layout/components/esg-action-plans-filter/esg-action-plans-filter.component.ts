import { AfterViewInit, Component, Input, OnInit } from '@angular/core';
import { UntypedFormBuilder } from '@angular/forms';
import { Observable, of } from 'rxjs';
import { switchMap } from 'rxjs/operators';
import { ESGActionPlansFilter } from 'src/app/reporting-dashboard/models/esgActionPlans-filter';
import { Filter } from 'src/app/reporting-dashboard/models/Filter';
import { DashboardLayoutService } from 'src/app/reporting-dashboard/services/dashboard-layout.service';
import { DashboardStore } from 'src/app/reporting-dashboard/store/dashboard.store';
import { ReportingTypes } from 'src/app/utils/config/Reporting-Utils';
import { SearchService } from 'src/app/utils/services/search.service';
import { SubSink } from 'subsink';
import { isNil } from 'lodash';

@Component({
  selector: 'app-esg-action-plans-filter',
  templateUrl: './esg-action-plans-filter.component.html',
  styleUrls: ['./esg-action-plans-filter.component.css'],
})
export class EsgActionPlansFilterComponent implements OnInit, AfterViewInit {
  selectedCompanies: any[] = [];
  startDate = undefined;
  endDate = undefined;
  esgActionPlansFilterForm = this.fb.group({
    companies: [this.selectedCompanies],
    startDate: this.startDate,
    endDate: this.endDate,
  });
  reportingTypes = ReportingTypes;
  subs = new SubSink();

  constructor(
    private fb: UntypedFormBuilder,
    public searchService: SearchService,
    private dashboardStore: DashboardStore,
    private dashboardLayoutService: DashboardLayoutService,
  ) {
    this.subs.sink = this.esgActionPlansFilterForm.valueChanges
      .pipe(switchMap((valueChanges) => this.convertFormToCashflowFilter(valueChanges)))
      .subscribe((filter: ESGActionPlansFilter) => this.dashboardStore.esgActionPlansFilter.next(filter));
  }

  ngOnInit() {
    this.subs.sink = this.esgActionPlansFilterForm.valueChanges
      .pipe(switchMap((valueChanges) => this.convertFormToCashflowFilter(valueChanges)))
      .subscribe((filter: ESGActionPlansFilter) => this.dashboardStore.esgActionPlansFilter.next(filter));
  }
  ngAfterViewInit(): void {
    this.fillInWithSelectedFilter();
  }
  convertFormToCashflowFilter = (formValue: any): Observable<ESGActionPlansFilter> => {
    let filter = new ESGActionPlansFilter();
    formValue.companies.map((company) => filter.companies.push(company.id));
    if (!isNil(formValue.startDate)) {
      filter.startDate = formatDate(formValue.startDate);
    } else if (this.startDate) {
      filter.startDate = this.startDate;
    }
    if (!isNil(formValue.endDate)) {
      filter.endDate = formatDate(formValue.endDate);
    } else if (this.endDate) {
      filter.endDate = this.endDate;
    }
    return of(filter);
  };
  fillInWithSelectedFilter() {
    this.dashboardStore.selectedFields.subscribe((filter) => {
      filter.companies.forEach((company) => {
        this.selectedCompanies.push({ id: company.id, name: company.alias });
      });
      this.startDate = filter.startDate;
      this.endDate = filter.endDate;
    });
  }

  ngOnDestroy(): void {
    this.subs.unsubscribe();
  }
}
function formatDate(date) {
  let d = date,
    month = `${d.getMonth() + 1}`,
    day = `${d.getDate()}`,
    year = d.getFullYear();

  if (month.length < 2) month = `0${month}`;
  if (day.length < 2) day = `0${day}`;

  return [day, month, year].join('/');
}
