import { Component, Inject } from '@angular/core';
import { OverlayPanel } from 'primeng/overlaypanel';
import { saveAs } from 'file-saver';
import { isNil } from 'lodash';
import { noop } from 'jquery';
import { DashboardCharts } from '../../models/dashboard-chart';
import { State } from '../../models/state';
import { ChartService } from '../../services/chart.service';
import { DashboardIndicators } from '../../models/dashboard-indicators';
import * as Highcharts from 'highcharts';
import { ProfileServiceInterface } from '../../interfaces/profile.service.interface';
import { FundServiceInterface } from '../../interfaces/fund.service.interface';
import { PaginationConfig } from '../../models/pagination-config';
import { FeatureToggleServiceInterface } from '../../interfaces/feature.toggle.service.interface';
import { DashboardServiceInterface } from '../../interfaces/dashboard.service.interface';
import { NumberFormatPipe } from 'utils-lib';

@Component({
  selector: 'dashboard-window',
  templateUrl: './dashboard-window.component.html',
  styleUrls: ['./dashboard-window.component.css'],
})
export class DashboardWindowComponent {
  data: any;
  styleSelector: number = 0;
  dashboardCordinates: any = { min: 0, max: 3 };
  Highcharts = Highcharts;
  chartConstructor = 'chart';
  item: { id: number };

  carouselItems = [
    { id: 1, name: 'First Div' },
    { id: 2, name: 'Second Div' },
  ];

  state: State = new State();
  portfoliotable: any[] = [];
  fundPerformanceList: any[] = [];
  portfolioGridPaginationConfig: PaginationConfig = new PaginationConfig();
  dashboardIndicators: DashboardIndicators = new DashboardIndicators();
  dashboardCharts: DashboardCharts;
  companiesMetrics: any = {};
  metrics: any = {};

  cutOffDate: Date;
  uniqueFundsNames = [];
  todayDate: Date = new Date();
  isLoadedFundsPerformance: boolean = false;
  isLoadedFundsNames: boolean = false;
  isLoadedSectorIndicators: boolean = false;
  isLoadedCountryIndicators: boolean = false;
  loading: boolean = true;

  constructor(
    @Inject('ProfileService') private profileService: ProfileServiceInterface,
    @Inject('DashboardService') private dashboardService: DashboardServiceInterface,
    @Inject('FundService') private fundService: FundServiceInterface,
    @Inject('TranslateService') translate: any,
    private chartService: ChartService,
    @Inject('CONFIG') private config: any,
    @Inject('FeatureToggleService') private featureToggleService: FeatureToggleServiceInterface,
  ) {
    this.dashboardCharts = new DashboardCharts(new NumberFormatPipe(config));
    translate.get('INVESTOR_PORTAL.DASHBOARD.PAID_IN_CAPITAL').subscribe((translation) => {
      this.dashboardCharts.paidInLabel = translation;
    });
  }

  async ngOnInit() {
    this.loading = true;
    try {
      this.initialization();
      await this.fundService
        .getCutOffDate(this.data?.investorId)
        .toPromise()
        .then((res) => (this.cutOffDate = !isNil(res) ? new Date(res) : new Date()));
      this.getFundCharts();
      this.getPortfolioGridPage();
      this.getMetrics();
      this.getPortfolioChartsData();
    } catch (error) {
      console.log('Error', error);
    } finally {
      this.loading = false;
      // this.spinnerLoading.emit(this.loading);
    }
  }

  initialization() {
    if (this.featureToggleService.isApplicable('INVESTOR_DASHBOARD_CHART_MODE.FUND_CHART')) {
      this.state.disabledFundTotalColumn = true;
      this.state.disabledBarChart = true;
      this.state.disabledGlobalPortfolioChart = true;
      this.state.disabledCutOffDate = false;
      this.state.isMCPOrFtiOrIandPOrRedMedOrCdg = true;
    }
  }

  onTabChange(event) {
    this.isLoadedSectorIndicators = false;
    this.isLoadedCountryIndicators = false;
    switch (event.index) {
      case 0: {
        this.getPortfolioChartsData();
        break;
      }
      default: {
        console.log('on tab change default');
        let index: number;
        index = event.index - 1;
        this.dashboardService.getSectorPercentageByFundId(this.fundPerformanceList[index].id).subscribe((res) => {
          this.dashboardIndicators.sectorSource = res;
          this.isLoadedSectorIndicators = true;
        });

        (this.state.disabledGlobalPortfolioChart
          ? this.dashboardService.getCountryRegionPercentageByFundId(
              this.fundPerformanceList[index].id,
              this.data?.investorId,
            )
          : this.dashboardService.getcountryOfOperationsPercentageByFundId(this.fundPerformanceList[index].id)
        ).subscribe((res) => {
          this.dashboardIndicators.countrySource = res;
          this.isLoadedCountryIndicators = true;
        });
      }
    }
  }

  getPortfolioChartsData() {
    this.dashboardService.getOverallSectorPercentage(this.data?.investorId).subscribe((res) => {
      this.dashboardIndicators.sectorSource = res;
      this.isLoadedSectorIndicators = true;
    });

    (this.state.disabledGlobalPortfolioChart
      ? this.dashboardService.getOverallCountryPercentageByCuttOffDate(this.data?.investorId)
      : this.dashboardService.getOverallCountryPercentage(this.data?.investorId)
    ).subscribe((res) => {
      this.dashboardIndicators.countrySource = res;
      this.isLoadedCountryIndicators = true;
    });
  }

  getPortfolioGridPage(paginationEvent?) {
    let pageNumber = paginationEvent == undefined ? 1 : paginationEvent.first / paginationEvent.rows + 1;
    console.log(pageNumber);
    this.dashboardService.getFundsPortfolio(pageNumber, null, 1, 20, this.data?.investorId).subscribe((res) => {
      this.portfolioGridPaginationConfig.totalRecords = res['count'];
      this.portfoliotable = res['results'];
    });
  }

  getFundCharts() {
    this.profileService.getFundsPerformanceByInvestor(this.data?.investorId).subscribe((res) => {
      this.fundPerformanceList = this.sortByYearDesc(res['results']);
      this.getUniqueFundsNames();
      this.fundPerformanceList = this.filterFundPerformanceListByFundName();
      this.dashboardCharts.totals = res['totals'];
      this.setStyleSelector();
      this.state.disabledBarChart ? noop : this.setBarChart();
      this.isLoadedFundsPerformance = true;
    });
    if (this.featureToggleService.isApplicable('INVESTOR_DASHBOARD_CHART_MODE.FUND_CHART')) {
      this.profileService
        .getFundsChartPerformance(this.cutOffDate ? this.cutOffDate.getTime() : null, this.data?.investorId)
        .subscribe((res) => {
          res.map((fund) => {
            this.dashboardIndicators.distributedCapital.push(fund.distributedCapital);
            this.dashboardIndicators.residualValues.push(fund.residualValue);
            this.dashboardIndicators.totalContribution.push(fund.totalContribution);
            this.dashboardCharts.fundNames.push(fund.fundShortName);
          });
          this.updateMoveRightLeftState();
          this.updateFundChartSeries();
          this.isLoadedFundsNames = true;
        });
    }
  }

  getUniqueFundsNames() {
    this.uniqueFundsNames = [];
    for (const item of this.fundPerformanceList) {
      if (!this.uniqueFundsNames[item.fundShortName]) {
        this.uniqueFundsNames[item.fundShortName] = true;
        this.uniqueFundsNames.push(item);
      }
    }
  }
  filterFundPerformanceListByFundName() {
    return this.fundPerformanceList.filter((fundPerformance) => {
      if (!this.uniqueFundsNames.includes(fundPerformance.fundShortName)) {
        this.uniqueFundsNames.push(fundPerformance.fundShortName);
        return true;
      }
      return false;
    });
  }

  updateMoveRightLeftState() {
    this.state.disabledMoveRight = !(this.dashboardCordinates.max < this.dashboardCharts.fundNames.length - 1);
    this.state.disabledMoveLeft = !(this.dashboardCordinates.min > 0);
  }
  getMetrics() {
    this.dashboardService.getMetricsByInvestor(this.data?.investorId).subscribe((res) => {
      console.log(res);
      this.metrics = res;
    });
  }

  setBarChart() {
    this.fundPerformanceList.map((fund) => {
      this.dashboardCharts.fundNames.push(`${fund.fundShortName}(${fund.year})`);
      this.dashboardIndicators.residualValue.push(fund.residualValue);
      this.dashboardIndicators.paidInCap.push(fund.paidInCapital);
      this.dashboardIndicators.distCap.push(fund.distributedCapital);
      this.dashboardIndicators.grossIrr.push(fund.grossIRR);
    });
    this.updateBarChartSeries();
  }

  updateBarChartSeries() {
    let data = {
      paidInLabel: this.dashboardCharts.paidInLabel,
      paidInCap: this.dashboardIndicators.paidInCap,
      distCap: this.dashboardIndicators.distCap,
      grossIrr: this.dashboardIndicators.grossIrr,
    };
    this.dashboardCharts.barchart = this.chartService.updateBarChartSeries(
      this.dashboardCharts.fundNames,
      data,
      this.dashboardCordinates,
      new NumberFormatPipe(this.config),
    );
  }

  updateFundChart() {
    this.featureToggleService.isApplicable('INVESTOR_DASHBOARD_CHART_MODE.FUND_CHART')
      ? this.updateFundChartSeries()
      : this.updateBarChartSeries();
  }
  updateFundChartSeries() {
    let data = {
      totalContribution: this.dashboardIndicators.totalContribution,
      residualValues: this.dashboardIndicators.residualValues,
      distributedCapital: this.dashboardIndicators.distributedCapital,
    };
    this.dashboardCharts.fundChart = this.chartService.updateFundChartSeries(
      this.dashboardCharts.fundNames,
      data,
      this.dashboardCordinates,
      new NumberFormatPipe(this.config),
    );
  }
  getSectorNamesAsString(sectors: any[]) {
    return sectors.map((sector) => sector.name).join(',');
  }

  exportCapitalAccount() {
    this.dashboardService.exportCapitalAccount(this.data?.investorId).subscribe((res) => {
      this.dashboardService.downloadFile(res['id']).subscribe((res) => {
        const data = new Blob([res], { type: 'application/octet-stream' });
        saveAs(data, 'CapitalAccount.csv');
      });
    });
  }

  sortByYearDesc(funds: any[]) {
    let sortedArray: any[] = [];
    while (funds.length != 0) {
      let year = 0;
      let selectedFund: any;
      funds.map((fund) => {
        if (fund.year >= year) {
          year = fund.year;
          selectedFund = fund;
        } else if (fund.year == year && fund.fundShortName < selectedFund.fundShortName) {
          selectedFund = fund;
        }
      });
      sortedArray.push(selectedFund);
      funds.splice(funds.indexOf(selectedFund), 1);
    }
    return sortedArray;
  }

  showPanel($event, panel: OverlayPanel, id) {
    let target = <HTMLElement>document.getElementById(`sector-deal-${id}`);
    panel.toggle($event, target);
  }

  setStyleSelector() {
    switch (this.fundPerformanceList.length) {
      case 1: {
        this.styleSelector = 1;
        this.state.show = true;
        break;
      }
      case 2: {
        this.styleSelector = 2;
        this.state.show = true;
        break;
      }
      case 3: {
        this.styleSelector = 3;
        this.state.show = true;
        break;
      }
      case 4: {
        this.styleSelector = 4;
        this.state.show = true;
        break;
      }
      case 5: {
        this.styleSelector = 5;
        this.state.show = true;
        break;
      }
      case 6: {
        this.styleSelector = 6;
        this.state.show = true;
        break;
      }

      default: {
        this.styleSelector = 0;
        this.state.show = true;
        break;
      }
    }
  }

  moveRight() {
    if (this.dashboardCordinates.max < this.dashboardCharts.fundNames.length - 1) {
      this.dashboardCordinates.min += 4;
      this.dashboardCordinates.max += 4;
      this.updateFundChart();
      this.updateMoveRightLeftState();
    }
  }

  moveLeft() {
    if (this.dashboardCordinates.min > 0) {
      this.dashboardCordinates.min -= 4;
      this.dashboardCordinates.max -= 4;
      this.updateFundChart();
      this.updateMoveRightLeftState();
    }
  }

  windowParameters(): any {
    let options: any = {};
    options.width = 1400;
    options.height = 700;
    return options;
  }
}
