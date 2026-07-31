import { Component, OnInit, OnDestroy, AfterViewInit, ViewChild, Input } from '@angular/core';
import { SearchService } from '../../../../utils/services/search.service';
import { UntypedFormBuilder } from '@angular/forms';
import { DealService } from '../../../../deal/services/deal.service';
import { switchMap, tap, skip, filter } from 'rxjs/operators';
import { Filter } from '../../../models/Filter';
import { Observable, of } from 'rxjs';
import { DashboardStore } from '../../../store/dashboard.store';
import { SubSink } from 'subsink';
import { ActiveFundsService } from 'src/app/fund/services/active-funds.service';
import { DashboardLayoutService } from 'src/app/reporting-dashboard/services/dashboard-layout.service';
import { SectorsTreeComponent } from 'src/app/utils/components/sectors-tree/sectors-tree.component';
import { ReportingEventsService } from 'src/app/reporting-dashboard/SharedEvents/ReportingEvents.service';
import { ParameterStorageService } from 'src/app/utils/services/parameter-storage.service';

@Component({
  selector: 'deal-filter',
  templateUrl: './deal-filter.component.html',
  styleUrls: ['./deal-filter.component.css'],
})
export class DealFilterComponent implements OnInit, AfterViewInit, OnDestroy {
  @ViewChild(SectorsTreeComponent) sectors: SectorsTreeComponent;
  @Input() reportingType;
  statusNames: any[] = [];
  selectedFunds: any[] = [];
  selectedSectors: any[] = [];
  selectedOffices: any[] = [];
  selectedStatus: any[] = [];
  offices: any[];
  selectedCountries: any[] = [];
  investmentRanges: any = [];
  selectedInvestmentRanges = [];
  startInvestDate = undefined;
  endInvestDate = undefined;
  startExitDate = undefined;
  endExitDate = undefined;
  filterId: number;
  selectedEandSCategories = [];
  eAndsCategories = [];
  exitTypes = [];
  selectedExitTypes = [];
  selectedInvestementRanges = [];
  dealsFilterForm = this.fb.group({
    sectors: [[]],
    funds: [this.selectedFunds],
    officesInCharge: [this.selectedOffices],
    countries: [this.selectedCountries],
    dealStatus: [this.selectedStatus],
    investementRange: [this.selectedInvestmentRanges],
    exitTypes: [this.selectedExitTypes],
    startInvestDate: this.startInvestDate,
    endInvestDate: this.endInvestDate,
    startExitDate: this.startExitDate,
    endExitDate: this.endExitDate,
    eAndsCategorie: [this.selectedEandSCategories],
  });
  private subs = new SubSink();

  constructor(
    private fb: UntypedFormBuilder,
    public searchService: SearchService,
    private dealService: DealService,
    private dashboardStore: DashboardStore,
    private fundService: ActiveFundsService,
    private dashboardLayoutService: DashboardLayoutService,
    private eventService: ReportingEventsService,
    private parameterStorageService: ParameterStorageService,
  ) {}

  ngOnInit() {
    this.getFilterParameters();
    this.getAllDealStatusNames();
    this.getAllInvestementRanges();

    this.subs.sink = this.dealsFilterForm.valueChanges
      .pipe(switchMap((valueChanges) => this.convertFormToFilter(valueChanges)))
      .subscribe((filter: Filter) => this.dashboardStore.dealFilter.next(filter));
  }
  ngAfterViewInit(): void {
    this.dashboardStore.selectedFields.subscribe((filter) => {
      this.fillInWithSelectedFilter(filter);
    });
  }

  getFilterParameters = () => {
    let data = this.parameterStorageService.dealFilterParameters;
    this.eAndsCategories = data.eandsCategories;
    this.offices = data.offices;
    this.exitTypes = data.exitTypes;
  };
  getAllDealStatusNames() {
    this.dashboardLayoutService.getAllDealStatusNames().subscribe((res) => {
      res.forEach((e) => this.statusNames.push({ label: e }));
    });
  }
  getAllInvestementRanges() {
    this.dashboardLayoutService.getAllInvestementRanges().subscribe((res) => {
      res.forEach((e) => this.investmentRanges.push({ value: e }));
    });
  }
  convertFormToFilter = (formValue: any): Observable<Filter> => {
    const filter = new Filter();
    filter.id = this.filterId;
    this.settingFilter(formValue, filter);
    return of(filter);
  };

  fillInWithSelectedFilter(filter: any) {
    this.filterId = filter.id;
    filter.funds.forEach((fund) => {
      this.selectedFunds.push(fund);
    });
    filter.exitTypes.forEach((e) => {
      this.selectedExitTypes.push(e);
    });
    filter.sectors.forEach((sector) => {
      this.selectedSectors.push(sector);
      this.sectors.selectedSectors.push(sector);
    });
    filter.locations.forEach((location) => {
      this.selectedCountries.push(location);
    });
    filter.officeInCharge.forEach((office) => {
      this.selectedOffices.push(office);
    });
    filter.status.forEach((status) => {
      this.selectedStatus.push(status);
    });
    filter.investementRanges.forEach((investementRange) => {
      this.selectedInvestementRanges.push(investementRange);
    });
    this.startInvestDate = filter.startInvestDate;
    this.endInvestDate = filter.endInvestDate;
    this.startExitDate = filter.startExitDate;
    this.endExitDate = filter.endExitDate;
  }

  ngOnDestroy(): void {
    this.subs.unsubscribe();
  }

  private settingFilter(formValue: any, filter: Filter) {
    formValue.funds.map((fund) => {
      this.selectedFunds.push(fund.id);
      filter.funds.push(fund.id);
    });
    formValue.officesInCharge.map((office) => filter.officeInCharge.push(office.id));
    formValue.sectors.map((sector) => filter.sectors.push(sector.id));
    formValue.countries.map((location) => filter.locations.push(location.id));
    formValue.dealStatus.map((dealStatus) => filter.status.push(dealStatus.label));
    formValue.investementRange.map((investementRange) => filter.investementRanges.push(investementRange.value));
    formValue.eAndsCategorie.map((e) => filter.eAndsCategories.push(e.value));
    formValue.exitTypes.map((e) => filter.exitTypes.push(e.value));

    if (formValue.startInvestDate) {
      filter.startInvestDate = formValue.startInvestDate;
    } else if (this.startInvestDate) {
      filter.startInvestDate = this.startInvestDate;
    }
    if (formValue.endInvestDate) {
      filter.endInvestDate = formValue.endInvestDate;
    } else if (this.endInvestDate) {
      filter.endInvestDate = this.endInvestDate;
    }
    if (formValue.startExitDate) {
      filter.startExitDate = formValue.startExitDate;
    } else if (this.startExitDate) {
      filter.startExitDate = this.startExitDate;
    }
    if (formValue.endExitDate) {
      filter.endExitDate = formValue.endExitDate;
    } else if (this.endExitDate) {
      filter.endExitDate = this.endExitDate;
    }
  }
}
