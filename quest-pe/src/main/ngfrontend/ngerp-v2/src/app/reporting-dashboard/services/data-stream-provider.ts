import { DashboardStore } from 'src/app/reporting-dashboard/store/dashboard.store';
import { Widgets } from '../models/Widgets-Utils';
import { BehaviorSubject } from 'rxjs';
import { DataStream } from '../models/DataStream';

export class DataStreamProvider {
  dataStreamMap: Map<string, any> = new Map<string, any>();

  constructor(private dashboardStore?: DashboardStore) {
    this.populateDataStreamMap();
  }

  populateDataStreamMap() {
    this.dataStreamMap.set(
      Widgets.OVERALL_METRICS,
      new DataStream(
        this.dashboardStore.overallStatsData,
        new BehaviorSubject<boolean>(false),
        this.dashboardStore.dealFilter,
      ),
    );
    this.dataStreamMap.set(
      Widgets.SECTORS_DISTRIBUTION,
      new DataStream(
        this.dashboardStore.sectorsDistributionData,
        this.dashboardStore.isSectorsDataLoading,
        this.dashboardStore.dealFilter,
      ),
    );
    this.dataStreamMap.set(
      Widgets.COUNTRIES_DISTRIBUTION,
      new DataStream(
        this.dashboardStore.countriesDistributionData,
        this.dashboardStore.isCountriesDataLoading,
        this.dashboardStore.dealFilter,
      ),
    );
    this.dataStreamMap.set(
      Widgets.SECTORS_DISTRIBUTION_PER_YEAR,
      new DataStream(
        this.dashboardStore.sectorsDistributionPerYearData,
        this.dashboardStore.isSectorsDistributionPerYearLoading,
        this.dashboardStore.dealFilter,
      ),
    );
    this.dataStreamMap.set(
      Widgets.COUNTRIES_DISTRIBUTION_PER_YEAR,
      new DataStream(
        this.dashboardStore.countriesDistributionPerYearData,
        this.dashboardStore.isCountriesDistributionPerYearLoading,
        this.dashboardStore.dealFilter,
      ),
    );
    this.dataStreamMap.set(
      Widgets.OPERATION_TYPE_DISTRIBUTION_PER_YEAR,
      new DataStream(
        this.dashboardStore.operationTypeStatsPerYearData,
        this.dashboardStore.isOperationTypeStatsPerYearDataLoading,
        this.dashboardStore.dealFilter,
      ),
    );
    this.dataStreamMap.set(
      Widgets.OPERATION_TYPE_DISTRIBUTION,
      new DataStream(
        this.dashboardStore.operationTypeDistributionData,
        this.dashboardStore.isOperationTypeDistributionLoading,
        this.dashboardStore.dealFilter,
      ),
    );
    this.dataStreamMap.set(
      Widgets.IRR_SECTOR,
      new DataStream(
        this.dashboardStore.irrCmData,
        this.dashboardStore.isIrrCmDataLoading,
        this.dashboardStore.dealFilter,
      ),
    );
    this.dataStreamMap.set(
      Widgets.IRR_COUNTRY,
      new DataStream(
        this.dashboardStore.irrCmCountryData,
        this.dashboardStore.isIrrCmCountryDataLoading,
        this.dashboardStore.dealFilter,
      ),
    );
    this.dataStreamMap.set(
      Widgets.COUNTRY_STATS,
      new DataStream(
        this.dashboardStore.countriesStatsData,
        this.dashboardStore.isCountriesStatsLoading,
        this.dashboardStore.dealFilter,
      ),
    );
    this.dataStreamMap.set(
      Widgets.COMPANY_DISTRIBUTION_PER_SECTOR,
      new DataStream(
        this.dashboardStore.companyDistributionPerSectorData,
        this.dashboardStore.isCompanyDistributionPerSectorLoading,
        this.dashboardStore.dealFilter,
      ),
    );
    this.dataStreamMap.set(
      Widgets.COMPANY_DISTRIBUTION_PER_COUNTRY,
      new DataStream(
        this.dashboardStore.companyDistributionPerCountryData,
        this.dashboardStore.isCompanyDistributionPerCountryLoading,
        this.dashboardStore.dealFilter,
      ),
    );
    this.dataStreamMap.set(
      Widgets.DEAL_DISTRIBUTION_PER_SECTOR,
      new DataStream(
        this.dashboardStore.dealDistributionPerSectorData,
        this.dashboardStore.isDealDistributionPerSectorLoading,
        this.dashboardStore.dealFilter,
      ),
    );
    this.dataStreamMap.set(
      Widgets.DEALS_PER_STATUS_DISTRIBUTION,
      new DataStream(
        this.dashboardStore.dealsDistributionPerStatusData,
        this.dashboardStore.isDealDistributionPerStatusLoading,
        this.dashboardStore.dealFilter,
      ),
    );
    this.dataStreamMap.set(
      Widgets.DEAL_DISTRIBUTION_PER_COUNTRY,
      new DataStream(
        this.dashboardStore.dealDistributionPerCountryData,
        this.dashboardStore.isDealDistributionPerCountryLoading,
        this.dashboardStore.dealFilter,
      ),
    );
    this.dataStreamMap.set(
      Widgets.FUNDS_DISTRIBUTION,
      new DataStream(
        this.dashboardStore.fundsDistributionData,
        this.dashboardStore.isFundsDistributionLoading,
        this.dashboardStore.fundRaisingFilter,
      ),
    );
    this.dataStreamMap.set(
      Widgets.FUND_STATUS_DISTRIBUTION,
      new DataStream(
        this.dashboardStore.fundStatusDistributionData,
        this.dashboardStore.isFundStatusDistributionLoading,
        this.dashboardStore.fundRaisingFilter,
      ),
    );
    this.dataStreamMap.set(
      Widgets.FUNDS_PER_STATUS_DISTRIBUTION,
      new DataStream(
        this.dashboardStore.fundsDistributionPerStatusData,
        this.dashboardStore.isFundsDistributionPerStatusLoading,
        this.dashboardStore.fundRaisingFilter,
      ),
    );
    this.dataStreamMap.set(
      Widgets.FUNDRAISINGS_PER_STATUS_DISTRIBUTION,
      new DataStream(
        this.dashboardStore.fundRaisingsDistributionPerStatusData,
        this.dashboardStore.isFundRaisingsDistributionPerStatusLoading,
        this.dashboardStore.fundRaisingFilter,
      ),
    );
    this.dataStreamMap.set(
      Widgets.INVESTORS_DISTRIBUTION,
      new DataStream(
        this.dashboardStore.investorsDistributionData,
        this.dashboardStore.isInvestorsDistributionLoading,
        this.dashboardStore.fundRaisingFilter,
      ),
    );
    this.dataStreamMap.set(
      Widgets.INVESTOR_STATUS_DISTRIBUTION,
      new DataStream(
        this.dashboardStore.investorStatusDistributionData,
        this.dashboardStore.isInvestorStatusDistributionLoading,
        this.dashboardStore.fundRaisingFilter,
      ),
    );
    this.dataStreamMap.set(
      Widgets.FUNDS_OWNERSHIP_INVESTOR_TYPE,
      new DataStream(
        this.dashboardStore.fundOwnershipByInvestorTypeData,
        this.dashboardStore.isFundOwnershipByInvestorTypeLoading,
        this.dashboardStore.fundRaisingFilter,
      ),
    );
    this.dataStreamMap.set(
      Widgets.TOP_N_INVESTORS,
      new DataStream(
        this.dashboardStore.topFundOwnersData,
        this.dashboardStore.isTopFundOwnersLoading,
        this.dashboardStore.fundRaisingFilter,
      ),
    );
    this.dataStreamMap.set(
      Widgets.INVESTMENT_CASHFLOW_DISTRIBUTION,
      new DataStream(
        this.dashboardStore.investmentCashflowDistributionData,
        this.dashboardStore.isInvestmentCashflowDistributionLoading,
        this.dashboardStore.cashflowFilter,
      ),
    );
    this.dataStreamMap.set(
      Widgets.INVESTOR_CASHFLOW_DISTRIBUTION,
      new DataStream(
        this.dashboardStore.investorCashflowDistributionData,
        this.dashboardStore.isInvestorCashflowDistributionLoading,
        this.dashboardStore.cashflowFilter,
      ),
    );
    this.dataStreamMap.set(
      Widgets.INVESTORS_PER_STATUS_DISTRIBUTION,
      new DataStream(
        this.dashboardStore.investorsDistributionPerStatusData,
        this.dashboardStore.isInvestorsDistributionPerStatusLoading,
        this.dashboardStore.cashflowFilter,
      ),
    );
    this.dataStreamMap.set(
      Widgets.ESG_ACTION_PLANS,
      new DataStream(
        this.dashboardStore.esgActionPlansData,
        this.dashboardStore.esgActionPlansLoading,
        this.dashboardStore.esgActionPlansFilter,
      ),
    );
    this.dataStreamMap.set(
      Widgets.FUND_COMMITMENTS_BY_INVESTOR,
      new DataStream(
        this.dashboardStore.fundCommitmentsByInvestorData,
        this.dashboardStore.fundCommitmentsByInvestorLoading,
        this.dashboardStore.fundRaisingFilter,
      ),
    );
    this.dataStreamMap.set(
      Widgets.INVESTOR_COMMITMENTS_BY_FUND,
      new DataStream(
        this.dashboardStore.investorCommitmentsByFundData,
        this.dashboardStore.investorCommitmentsByFundLoading,
        this.dashboardStore.cashflowFilter,
      ),
    );
    this.dataStreamMap.set(
      Widgets.CUSTOM_WIDGET,
      new DataStream(
        this.dashboardStore.financialsCustomWidgetData,
        this.dashboardStore.isFinancialsCustomWidgetLoading,
        null,
      ),
    );
  }

  getDataStream(key: string): BehaviorSubject<any> {
    return this.dataStreamMap.get(key).dataStream;
  }

  getLoadingStream(key: string): BehaviorSubject<any> {
    return this.dataStreamMap.get(key).loadingStream;
  }

  getFilterStream(key: string): BehaviorSubject<any> {
    return this.dataStreamMap.get(key).filterStream;
  }
}
