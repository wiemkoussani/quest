import { AfterViewInit, Component, Input, OnDestroy, OnInit } from '@angular/core';
import { UntypedFormBuilder } from '@angular/forms';
import { SearchService } from '../../../../utils/services/search.service';
import { ReportingTypes } from '../../../../utils/config/Reporting-Utils';
import { Observable, of } from 'rxjs';
import { CashflowFilter } from '../../../models/cashflow-filter';
import { isNil } from 'lodash';
import { switchMap } from 'rxjs/operators';
import { SubSink } from 'subsink';
import { DashboardStore } from '../../../store/dashboard.store';
import { Filter } from 'src/app/reporting-dashboard/models/Filter';
import { ActiveFundsService } from 'src/app/fund/services/active-funds.service';
import { DashboardLayoutService } from 'src/app/reporting-dashboard/services/dashboard-layout.service';

@Component({
  selector: 'cashflow-filter',
  templateUrl: './cashflow-filter.component.html',
  styleUrls: ['./cashflow-filter.component.css'],
})
export class CashflowFilterComponent implements OnInit, AfterViewInit, OnDestroy {
  @Input() reportingType: number;
  startDate = undefined;
  endDate = undefined;
  selectedFunds: any[] = [];
  selectedInvestors: any[] = [];
  selectedCompanies: any[] = [];
  cashflowFilterForm = this.fb.group({
    companies: [this.selectedCompanies],
    funds: [this.selectedFunds],
    investors: [this.selectedInvestors],
    startDate: this.startDate,
    endDate: this.endDate,
  });
  reportingTypes = ReportingTypes;
  subs = new SubSink();

  constructor(
    private fb: UntypedFormBuilder,
    public searchService: SearchService,
    private dashboardStore: DashboardStore,
    private fundService: ActiveFundsService,
    private dashboardLayoutService: DashboardLayoutService,
  ) {}

  ngOnInit() {
    this.subs.sink = this.cashflowFilterForm.valueChanges
      .pipe(switchMap((valueChanges) => this.convertFormToCashflowFilter(valueChanges)))
      .subscribe((filter: any) => this.dashboardStore.cashflowFilter.next(filter));
  }
  ngAfterViewInit(): void {
    this.fillInWithSelectedFilter();
  }
  convertFormToCashflowFilter = (formValue: any): Observable<CashflowFilter> => {
    let filter = new CashflowFilter();
    formValue.funds.map((fund) => filter.funds.push(fund.id));
    formValue.investors.map((investor) => filter.investors.push(investor.id));
    formValue.companies.map((company) => filter.companies.push(company.id));
    if (!isNil(formValue.startDate)) {
      filter.cashflowStartDate = formValue.startDate;
    } else if (this.startDate) {
      formValue.startDate = this.startDate;
    }
    if (!isNil(formValue.endDate)) {
      filter.cashflowEndDate = formValue.endDate;
    } else if (this.endDate) {
      formValue.endDate = this.endDate;
    }
    return of(filter);
  };

  fillInWithSelectedFilter() {
    this.dashboardStore.selectedFields.subscribe((filter) => {
      filter.funds.forEach((fund) => {
        this.selectedFunds.push({ id: fund.id, name: fund.shortName });
      });
      filter.companies.forEach((company) => {
        this.selectedCompanies.push({ id: company.id, name: company.alias });
      });
      filter.investors.forEach((investor) => {
        this.selectedInvestors.push({ id: investor.id, name: investor.shortName });
      });
      this.startDate = filter.cashflowStartDate;
      this.endDate = filter.cashflowEndDate;
    });
  }
  ngOnDestroy(): void {
    this.subs.unsubscribe();
  }
}
