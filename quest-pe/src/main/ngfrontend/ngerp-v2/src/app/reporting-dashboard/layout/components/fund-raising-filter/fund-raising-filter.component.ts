import { AfterViewInit, Component, OnDestroy, OnInit } from '@angular/core';
import { SubSink } from 'subsink';
import { UntypedFormBuilder } from '@angular/forms';
import { SearchService } from '../../../../utils/services/search.service';
import { switchMap } from 'rxjs/operators';
import { FundRaisingFilter } from '../../../models/FundRaisingFilter';
import { Observable, of } from 'rxjs';
import { DashboardStore } from '../../../store/dashboard.store';
import { DashboardLayoutService } from 'src/app/reporting-dashboard/services/dashboard-layout.service';
import { ActiveFundsService } from 'src/app/fund/services/active-funds.service';
import { Filter } from 'src/app/reporting-dashboard/models/Filter';

@Component({
  selector: 'fund-raising-filter',
  templateUrl: './fund-raising-filter.component.html',
  styleUrls: ['./fund-raising-filter.component.css'],
})
export class FundRaisingFilterComponent implements OnInit, AfterViewInit, OnDestroy {
  selectedFunds: any[] = [];
  selectedInvestors: any[] = [];
  fundRaisingFilterForm = this.fb.group({
    funds: [this.selectedFunds],
    investors: [this.selectedInvestors],
  });
  private subs = new SubSink();

  constructor(
    private fb: UntypedFormBuilder,
    public searchService: SearchService,
    private dashboardStore: DashboardStore,
    private fundService: ActiveFundsService,
    private dashboardLayoutService: DashboardLayoutService,
  ) {}

  ngOnInit() {
    this.subs.sink = this.fundRaisingFilterForm.valueChanges
      .pipe(switchMap((valueChanges) => this.convertFormToFundRaisingFilter(valueChanges)))
      .subscribe((filter: any) => {
        this.dashboardStore.fundRaisingFilter.next(filter);
      });
  }
  ngAfterViewInit(): void {
    this.fillInWithSelectedFilter();
  }
  convertFormToFundRaisingFilter = (formValue: any): Observable<FundRaisingFilter> => {
    let filter = new FundRaisingFilter();
    formValue.funds.map((fund) => filter.funds.push(fund.id));
    formValue.investors.map((investor) => filter.investors.push(investor.id));
    return of(filter);
  };

  fillInWithSelectedFilter() {
    this.dashboardStore.selectedFields.subscribe((filter) => {
      filter.funds.forEach((fund) => {
        this.selectedFunds.push({ id: fund.id, name: fund.shortName });
      });
      filter.investors.forEach((investor) => {
        this.selectedInvestors.push({ id: investor.id, name: investor.investorEntity.name });
      });
    });
  }

  ngOnDestroy(): void {
    this.subs.unsubscribe();
  }
}
