import { Injectable, OnDestroy } from '@angular/core';
import { Filter } from '../models/Filter';
import { combineLatest, Observable, of } from 'rxjs';
import { skip, startWith, switchMap, takeUntil, tap } from 'rxjs/operators';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { DataStreamProvider } from './data-stream-provider';
import { DashboardStore } from '../store/dashboard.store';
import { Widgets } from '../models/Widgets-Utils';
import { ChartConfiguration } from '../models/chart-configuration';
import { CompanyDistributionComponent } from '../widgets/containers/company-distribution/company-distribution.component';
import { ReportingTypes } from '../../utils/config/Reporting-Utils';
import { GlobalContainerComponent } from '../widgets/containers/global-container/global-container.component';
import { SubSink } from 'subsink';
import { MapChartComponent } from '../widgets/containers/map-chart/map-chart.component';
import { CustomWidgetComponent } from '../widgets/containers/custom-widget/custom-widget.component';
import { MapChartServiceService } from './mapChartService.service';
import {
  DEAL_TEMPLATES,
  INVESTEMENT_TEMPLATES,
  INVESTOR_TEMPLATES,
  FUND_RAISING_TEMPLATES,
  ESG_TEMPLATES,
  VARIOUS_TEMPLATES,
} from '../store/Charttemplates';

@Injectable()
export class WidgetsConfigService extends BaseHttpService implements OnDestroy {
  dataStreamProvider = new DataStreamProvider(this.dashboardStore);
  subs = new SubSink();
  configMap: Map<string, any> = new Map<string, any>();
  private _dealsWidgetsMap: Map<string, any> = new Map<string, any>();
  private _fundRaisingWidgetsMap: Map<string, any> = new Map<string, any>();
  private _investmentCashflowWidgetsMap: Map<string, any> = new Map<string, any>();
  private _investorCashflowWidgetsMap: Map<string, any> = new Map<string, any>();
  private _esgActionPlansWidgetsMap: Map<string, any> = new Map<string, any>();
  private _financialsWidgetsMap: Map<string, any> = new Map<string, any>();
  private _widgetsByReportingType: Map<number, Map<string, any>> = new Map<number, any>();
  private _inDisplayComponents: Map<number, string[]> = new Map<number, string[]>();

  constructor(
    private httpClient: HttpClient,
    public dashboardStore: DashboardStore,
    private mapChartServiceService: MapChartServiceService,
  ) {
    super('');
    this.populateConfigMaps();
    this.populateReportingTypeToWidgetsMap();
    this.subscribeToFilterSubjects();
  }

  populateConfigMaps() {
    this._dealsWidgetsMap.set(Widgets.OVERALL_METRICS, {
      url: '/reporting/filter/metrics',
      component: GlobalContainerComponent,
    });
    this._dealsWidgetsMap.set(Widgets.SECTORS_DISTRIBUTION, {
      url: '/reporting/filter/sectors',
      component: GlobalContainerComponent,
      chartConfig: new ChartConfiguration('Sectors Distribution', 'participation', true, 'Amount'),
    });
    this._dealsWidgetsMap.set(Widgets.COUNTRIES_DISTRIBUTION, {
      url: '/reporting/filter/countries',
      component: GlobalContainerComponent,
      chartConfig: new ChartConfiguration('Countries Distribution', 'participation', true, 'Amount'),
    });
    this._dealsWidgetsMap.set(Widgets.OPERATION_TYPE_DISTRIBUTION, {
      url: '/reporting/filter/operation-type-stats',
      component: GlobalContainerComponent,
      chartConfig: ChartConfiguration.getNoDrilldownConfiguration('Operation Type Distribution', 'participation'),
    });
    this._dealsWidgetsMap.set(Widgets.SECTORS_DISTRIBUTION_PER_YEAR, {
      url: '/reporting/filter/sectors-per-year',
      component: GlobalContainerComponent,
      chartConfig: new ChartConfiguration('Sectors Distribution Per Year', null, true, null),
    });
    this._dealsWidgetsMap.set(Widgets.COUNTRIES_DISTRIBUTION_PER_YEAR, {
      url: '/reporting/filter/countries-per-year',
      component: GlobalContainerComponent,
      chartConfig: new ChartConfiguration('Countries Distribution Per Year', null, true, null),
    });
    this._dealsWidgetsMap.set(Widgets.OPERATION_TYPE_DISTRIBUTION_PER_YEAR, {
      url: '/reporting/filter/operation-type-per-year',
      component: GlobalContainerComponent,
      chartConfig: new ChartConfiguration('Operation Type Distribution Per Year', null, false),
    });
    this._dealsWidgetsMap.set(Widgets.IRR_SECTOR, {
      url: '/reporting/filter/irr-sector-simulation',
      component: GlobalContainerComponent,
      chartConfig: ChartConfiguration.getBarSplineConfiguration(
        'IRR and Cost Multiple (Sectors)',
        'IRR',
        'Cost Multiple',
      ),
    });
    this._dealsWidgetsMap.set(Widgets.IRR_COUNTRY, {
      url: '/reporting/filter/irr-country-simulation',
      component: GlobalContainerComponent,
      chartConfig: ChartConfiguration.getBarSplineConfiguration(
        'IRR and Cost Multiple (Countries)',
        'IRR',
        'Cost Multiple',
      ),
    });
    this._dealsWidgetsMap.set(Widgets.COUNTRY_STATS, {
      url: '/reporting/country-stats',
      component: MapChartComponent,
    });
    this._dealsWidgetsMap.set(Widgets.COMPANY_DISTRIBUTION_PER_SECTOR, {
      url: '/reporting/filter/companies-per-sector-distribution',
      component: CompanyDistributionComponent,
      chartConfig: ChartConfiguration.getGroupedBarChartConfiguration('Company Distribution Per Sector', [
        'In Portfolio',
        'Exited',
      ]),
    });
    this._dealsWidgetsMap.set(Widgets.COMPANY_DISTRIBUTION_PER_COUNTRY, {
      url: '/reporting/filter/companies-per-country-distribution',
      component: CompanyDistributionComponent,
      chartConfig: ChartConfiguration.getGroupedBarChartConfiguration('Company Distribution Per Country', [
        'In Portfolio',
        'Exited',
      ]),
    });
    this._dealsWidgetsMap.set(Widgets.DEAL_DISTRIBUTION_PER_SECTOR, {
      url: '/reporting/filter/deals-per-sector-distribution',
      component: CompanyDistributionComponent,
      chartConfig: ChartConfiguration.getGroupedBarChartConfiguration('Deal Distribution Per Sector', [
        'Co Investment',
        'Cross Investment',
        'InitialInvestment',
      ]),
    });
    this._dealsWidgetsMap.set(Widgets.DEAL_DISTRIBUTION_PER_COUNTRY, {
      url: '/reporting/filter/deals-per-country-distribution',
      component: CompanyDistributionComponent,
      chartConfig: ChartConfiguration.getGroupedBarChartConfiguration('Deal Distribution Per Country', [
        'Co Investment',
        'Cross Investment',
        'InitialInvestment',
      ]),
    });
    this._dealsWidgetsMap.set(Widgets.DEALS_PER_STATUS_DISTRIBUTION, {
      url: '/reporting/filter/deals-per-status',
      component: GlobalContainerComponent,
      chartConfig: new ChartConfiguration('Deals', 'status', false),
    });
    this._fundRaisingWidgetsMap.set(Widgets.FUNDS_DISTRIBUTION, {
      url: '/fund-raising-reporting/per-funds',
      component: GlobalContainerComponent,
      chartConfig: new ChartConfiguration('Funds Distribution'),
    });
    this._fundRaisingWidgetsMap.set(Widgets.FUND_STATUS_DISTRIBUTION, {
      url: '/fund-raising-reporting/per-status',
      component: GlobalContainerComponent,
      chartConfig: new ChartConfiguration('Fund Status Distribution'),
    });
    this._fundRaisingWidgetsMap.set(Widgets.INVESTORS_DISTRIBUTION, {
      url: '/fund-raising-reporting/per-investors',
      component: GlobalContainerComponent,
      chartConfig: new ChartConfiguration('Investors Distribution'),
    });
    this._fundRaisingWidgetsMap.set(Widgets.INVESTOR_STATUS_DISTRIBUTION, {
      url: '/fund-raising-reporting/per-investor-status',
      component: GlobalContainerComponent,
      chartConfig: new ChartConfiguration('Investor Status Distribution'),
    });
    this._fundRaisingWidgetsMap.set(Widgets.FUNDS_OWNERSHIP_INVESTOR_TYPE, {
      url: '/fund-raising-reporting/funds-ownership-investor-category',
      component: GlobalContainerComponent,
      chartConfig: new ChartConfiguration('Funds Ownership By Investor Type', 'participation', false),
    });
    this._fundRaisingWidgetsMap.set(Widgets.FUNDS_PER_STATUS_DISTRIBUTION, {
      url: '/fund-raising-reporting/fund-per-status',
      component: GlobalContainerComponent,
      chartConfig: new ChartConfiguration('Funds', 'participation', false),
    });
    this._fundRaisingWidgetsMap.set(Widgets.FUNDRAISINGS_PER_STATUS_DISTRIBUTION, {
      url: '/fund-raising-reporting/top-fund-owners/filter/fund-raising-per-status-distribution',
      component: GlobalContainerComponent,
      chartConfig: new ChartConfiguration('FundRaisings', 'participation', false),
    });
    this._fundRaisingWidgetsMap.set(Widgets.FUND_COMMITMENTS_BY_INVESTOR, {
      url: '/fund-raising-reporting/fund-commitment/investors',
      component: GlobalContainerComponent,
      chartConfig: new ChartConfiguration('Investors', 'Amount', false),
    });
    this._fundRaisingWidgetsMap.set(Widgets.TOP_N_INVESTORS, {
      url: '/fund-raising-reporting/top-fund-owners',
      component: GlobalContainerComponent,
      chartConfig: { number: 10 },
    });
    this._investmentCashflowWidgetsMap.set(Widgets.INVESTMENT_CASHFLOW_DISTRIBUTION, {
      url: '/cashflows-reporting/investment-cashflows-distribution/transaction-nature',
      component: GlobalContainerComponent,
      chartConfig: new ChartConfiguration('Investment Cashflows Distribution', 'Amount', true, 'Amount'),
    });
    this._investorCashflowWidgetsMap.set(Widgets.INVESTOR_CASHFLOW_DISTRIBUTION, {
      url: '/cashflows-reporting/investor-cashflows-distribution/cashflow-type',
      component: GlobalContainerComponent,
      chartConfig: new ChartConfiguration('Investor Cashflows Distribution', 'Amount', true, 'Amount'),
    });
    this._investorCashflowWidgetsMap.set(Widgets.INVESTORS_PER_STATUS_DISTRIBUTION, {
      url: '/cashflows-reporting/investor-per-status',
      component: GlobalContainerComponent,
      chartConfig: new ChartConfiguration('Investors', 'Amount', false),
    });
    this._investorCashflowWidgetsMap.set(Widgets.INVESTOR_COMMITMENTS_BY_FUND, {
      url: '/fund-raising-reporting/investor-commitment/funds',
      component: GlobalContainerComponent,
      chartConfig: new ChartConfiguration('Investors', 'Amount', false),
    });
    this._financialsWidgetsMap.set(Widgets.CUSTOM_WIDGET, {
      url: '/financials-reporting',
      component: CustomWidgetComponent,
      chartConfig: new ChartConfiguration('Custom Widget'),
    });
    this._esgActionPlansWidgetsMap.set(Widgets.ESG_ACTION_PLANS, {
      url: '/reporting/esg-action-plans',
      component: GlobalContainerComponent,
      chartConfig: new ChartConfiguration('ESG Action Plans', 'Amount', false),
    });
    this.configMap = new Map<string, any>([
      ...this._dealsWidgetsMap,
      ...this._fundRaisingWidgetsMap,
      ...this._investmentCashflowWidgetsMap,
      ...this._investorCashflowWidgetsMap,
      ...this._esgActionPlansWidgetsMap,
      ...this._financialsWidgetsMap,
    ]);
  }

  populateReportingTypeToWidgetsMap() {
    this._widgetsByReportingType.set(ReportingTypes.DEAL, this._dealsWidgetsMap);
    this._widgetsByReportingType.set(ReportingTypes.FUND_RAISING, this._fundRaisingWidgetsMap);
    this._widgetsByReportingType.set(ReportingTypes.INVESTMENT_CASHFLOW, this._investmentCashflowWidgetsMap);
    this._widgetsByReportingType.set(ReportingTypes.INVESTOR_CASHFLOW, this._investorCashflowWidgetsMap);
    this._widgetsByReportingType.set(ReportingTypes.ESG_ACTION_PLANS, this._esgActionPlansWidgetsMap);
    this._widgetsByReportingType.set(ReportingTypes.FINANCIALS, this._financialsWidgetsMap);
    this._widgetsByReportingType.set(ReportingTypes.VARIOUS_DASHBOARDS, this.configMap);
  }

  get allWidgetsMap(): Map<string, any> {
    return this.configMap;
  }

  get inDisplayComponents(): Map<number, string[]> {
    return this._inDisplayComponents;
  }

  getWidgetNames(reportingType: number): string[] {
    let map: Map<string, any> = this._widgetsByReportingType.get(reportingType);
    let widgetNames: string[] = [];
    map.forEach((value, key) => {
      widgetNames.push(key);
    });
    return widgetNames;
  }

  getAllWidgetNames() {
    return this._widgetsByReportingType;
  }

  subscribeToFilterSubjects() {
    this.subs.sink = this.dashboardStore.dealFilter
      .pipe(
        switchMap((filter: Filter) =>
          this.createCombinedStateObservable(filter, [
            ...new Set(this.dashboardStore.usedWidgets.filter((e) => DEAL_TEMPLATES.includes(e))),
          ]),
        ),
      )
      .subscribe();

    this.subs.sink = this.dashboardStore.fundRaisingFilter
      .pipe(
        switchMap((filter: Filter) =>
          this.createCombinedStateObservable(filter, [
            ...new Set(this.dashboardStore.usedWidgets.filter((e) => FUND_RAISING_TEMPLATES.includes(e))),
          ]),
        ),
      )
      .subscribe();

    this.subs.sink = this.dashboardStore.cashflowFilter
      .pipe(
        switchMap((filter: Filter) =>
          this.createCombinedStateObservable(filter, [
            ...new Set(
              this.dashboardStore.usedWidgets.filter(
                (e) => INVESTOR_TEMPLATES.includes(e) || INVESTEMENT_TEMPLATES.includes(e),
              ),
            ),
          ]),
        ),
      )
      .subscribe();

    this.subs.sink = this.dashboardStore.esgActionPlansFilter
      .pipe(
        switchMap((filter: any) =>
          this.createCombinedStateObservable(filter, [
            ...new Set(this.dashboardStore.usedWidgets.filter((e) => ESG_TEMPLATES.includes(e))),
          ]),
        ),
      )
      .subscribe();
  }

  createCombinedStateObservable = (filter: any, inDisplayComponents): Observable<any> => {
    let effectHandlers: Observable<any>[] = [];
    inDisplayComponents.map((key: string) => effectHandlers.push(this.createEffectHandler(filter, key)));
    return combineLatest(effectHandlers).pipe(
      tap((combinedState: any[]) => this.createNewState(combinedState, inDisplayComponents)),
    );
  };

  createEffectHandler = (filter: any, key: string): Observable<any> => {
    return this.getFilteredData(filter, key).pipe(startWith(null));
  };

  createNewState = (combinedState: any[], inDisplayComponents: string[]) => {
    for (let i = 0; i < inDisplayComponents.length; i++) {
      this.changeState(combinedState[i], inDisplayComponents[i]);
    }
  };

  getInitialData = (key: string) => {
    if (this.dataStreamProvider.getFilterStream(key) != null) {
      this.getFilteredData(this.dataStreamProvider.getFilterStream(key).getValue(), key)
        .pipe(takeUntil(this.dataStreamProvider.getFilterStream(key).pipe(skip(1))))
        .subscribe((data: any[]) => this.changeState(data, key));
    }
  };

  getFilteredData = (filter: any, key: any): Observable<any> => {
    this.mapChartServiceService.updatedFilter.next(filter);
    let uri = this.baseResourceURI + this.configMap.get(key).url;
    let options = { ...this.options };
    options.withCredentials = true;
    this.dataStreamProvider.getLoadingStream(key).next(true);
    return this.httpClient.post(uri, filter, options);
  };

  changeState = (data: any, key: string) => {
    this.dataStreamProvider.getDataStream(key).next(data);
    if (key == 'Country Stats') this.mapChartServiceService.initialData = of(data);
    this.dataStreamProvider.getLoadingStream(key).next(false);
  };

  getTemplateIndex(templateName: string, dashboardType: number): number {
    switch (dashboardType) {
      case 0:
        return DEAL_TEMPLATES.indexOf(templateName);
      case 1:
        return FUND_RAISING_TEMPLATES.indexOf(templateName);
      case 2:
        return INVESTEMENT_TEMPLATES.indexOf(templateName);
      case 3:
        return INVESTOR_TEMPLATES.indexOf(templateName);
      case 4:
        return ESG_TEMPLATES.indexOf(templateName);
      case 6:
        return VARIOUS_TEMPLATES.indexOf(templateName);
    }
  }
  getTemplateTotalNumber(reporingType: number) {
    switch (reporingType) {
      case 0:
        return DEAL_TEMPLATES.length;
      case 1:
        return FUND_RAISING_TEMPLATES.length;
      case 2:
        return INVESTEMENT_TEMPLATES.length;
      case 3:
        return INVESTOR_TEMPLATES.length;
      case 4:
        return ESG_TEMPLATES.length;
      case 6:
        return VARIOUS_TEMPLATES.length;
    }
  }
  ngOnDestroy(): void {
    this.subs.unsubscribe();
  }
}
