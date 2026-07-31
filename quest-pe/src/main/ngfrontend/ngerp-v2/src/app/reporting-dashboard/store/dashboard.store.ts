import { BehaviorSubject, Subject } from 'rxjs';
import { Injectable } from '@angular/core';
import { Filter } from '../models/Filter';
import { FundRaisingFilter } from '../models/FundRaisingFilter';
import { CashflowFilter } from '../models/cashflow-filter';
import { Widgets } from '../models/Widgets-Utils';
import { ESGActionPlansFilter } from '../models/esgActionPlans-filter';
import { DashboardLayout } from '../models/dashboard-layout';
import { SelectedFilter } from '../models/SelectedFilter';

@Injectable()
export class DashboardStore {
  dashboardSaved: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  dataUpdated: BehaviorSubject<string> = new BehaviorSubject<string>('');
  tmpFilter: BehaviorSubject<Filter> = new BehaviorSubject<Filter>(new Filter());
  usedWidgets: string[] = [];
  selectedFilter: BehaviorSubject<Filter> = new BehaviorSubject<Filter>(new Filter());
  selectedFields: BehaviorSubject<SelectedFilter> = new BehaviorSubject<SelectedFilter>(new SelectedFilter());
  dealFilter: BehaviorSubject<Filter> = new BehaviorSubject<Filter>(new Filter());
  fundRaisingFilter: BehaviorSubject<Filter> = new BehaviorSubject<Filter>(new Filter());
  cashflowFilter: BehaviorSubject<Filter> = new BehaviorSubject<Filter>(new Filter());
  esgActionPlansFilter: BehaviorSubject<ESGActionPlansFilter> = new BehaviorSubject<ESGActionPlansFilter>(
    new ESGActionPlansFilter(),
  );

  sectorsDistributionData: BehaviorSubject<any> = new BehaviorSubject<any>(null);
  isSectorsDataLoading: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  countriesDistributionData: BehaviorSubject<any> = new BehaviorSubject<any>(null);
  isCountriesDataLoading: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  irrCmData: BehaviorSubject<any> = new BehaviorSubject<any>(null);
  isIrrCmDataLoading: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  irrCmCountryData: BehaviorSubject<any> = new BehaviorSubject<any>(null);
  isIrrCmCountryDataLoading: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  countriesStatsData: BehaviorSubject<any> = new BehaviorSubject<any>(null);
  isCountriesStatsLoading: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  operationTypeDistributionData: BehaviorSubject<any> = new BehaviorSubject<any>(null);
  isOperationTypeDistributionLoading: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  sectorsDistributionPerYearData: BehaviorSubject<any> = new BehaviorSubject<any>(null);
  isSectorsDistributionPerYearLoading: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  countriesDistributionPerYearData: BehaviorSubject<any> = new BehaviorSubject<any>(null);
  isCountriesDistributionPerYearLoading: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  operationTypeStatsPerYearData: BehaviorSubject<any> = new BehaviorSubject<any>(null);
  isOperationTypeStatsPerYearDataLoading: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  companyDistributionPerSectorData: BehaviorSubject<any> = new BehaviorSubject<any>(null);
  isCompanyDistributionPerSectorLoading: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  companyDistributionPerCountryData: BehaviorSubject<any> = new BehaviorSubject<any>(null);
  isCompanyDistributionPerCountryLoading: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  dealDistributionPerSectorData: BehaviorSubject<any> = new BehaviorSubject<any>(null);
  isDealDistributionPerSectorLoading: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  dealDistributionPerCountryData: BehaviorSubject<any> = new BehaviorSubject<any>(null);
  isDealDistributionPerCountryLoading: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  dealsDistributionPerStatusData: BehaviorSubject<any> = new BehaviorSubject<any>(null);
  isDealDistributionPerStatusLoading: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  fundsDistributionData: BehaviorSubject<any> = new BehaviorSubject<any>(null);
  isFundsDistributionLoading: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  fundsDistributionPerStatusData: BehaviorSubject<any> = new BehaviorSubject<any>(null);
  isFundsDistributionPerStatusLoading: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  fundRaisingsDistributionPerStatusData: BehaviorSubject<any> = new BehaviorSubject<any>(null);
  isFundRaisingsDistributionPerStatusLoading: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  investorsDistributionData: BehaviorSubject<any> = new BehaviorSubject<any>(null);
  isInvestorsDistributionLoading: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  investorsDistributionPerStatusData: BehaviorSubject<any> = new BehaviorSubject<any>(null);
  isInvestorsDistributionPerStatusLoading: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  fundStatusDistributionData: BehaviorSubject<any> = new BehaviorSubject<any>(null);
  isFundStatusDistributionLoading: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  investorStatusDistributionData: BehaviorSubject<any> = new BehaviorSubject<any>(null);
  isInvestorStatusDistributionLoading: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  fundOwnershipByInvestorTypeData: BehaviorSubject<any> = new BehaviorSubject<any>(null);
  isFundOwnershipByInvestorTypeLoading: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  topFundOwnersData: BehaviorSubject<any> = new BehaviorSubject<any>(null);
  isTopFundOwnersLoading: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  investmentCashflowDistributionData: BehaviorSubject<any> = new BehaviorSubject<any>(null);
  isInvestmentCashflowDistributionLoading: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  investorCashflowDistributionData: BehaviorSubject<any> = new BehaviorSubject<any>(null);
  isInvestorCashflowDistributionLoading: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  esgActionPlansData: BehaviorSubject<any> = new BehaviorSubject<any>(null);
  esgActionPlansLoading: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  investorCommitmentsByFundData: BehaviorSubject<any> = new BehaviorSubject<any>(null);
  investorCommitmentsByFundLoading: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  fundCommitmentsByInvestorData: BehaviorSubject<any> = new BehaviorSubject<any>(null);
  fundCommitmentsByInvestorLoading: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  financialsCustomWidgetData: BehaviorSubject<any> = new BehaviorSubject<any>(null);
  isFinancialsCustomWidgetLoading: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  overallStatsData: BehaviorSubject<any> = new BehaviorSubject<any>(null);

  constructor() {}
}
