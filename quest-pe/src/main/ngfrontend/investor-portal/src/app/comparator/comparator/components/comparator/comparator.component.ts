import {
  Component,
  OnInit,
  Input,
  ViewChild,
  ViewContainerRef,
  ComponentFactoryResolver,
  ElementRef,
  ChangeDetectorRef,
} from '@angular/core';
import { SelectItem, SelectItemGroup, TreeNode } from 'primeng/api';
import { ComparatorService } from '../../services/comparator.service';
import { FinancialAnalysis } from '../../models/financial-analysis';
import { CustomTreeComponent } from '../../../../shared/components/custom-tree/custom-tree.component';
import * as Highcharts from 'highcharts';
import { ComparatorConfiguration } from '../../models/comparator-configuration';
import { IndicatorBloc } from '../../models/indicator-bloc';
import { PortalComparatorBloc } from '../../models/Portal-comparator-bloc';
import { OperationBloc } from '../../models/operation-bloc';
import { DocumentService } from '../../../../documents/services/document.service';
import { async } from 'rxjs/internal/scheduler/async';
import { isNil } from 'lodash';

@Component({
  selector: 'app-comparator',
  templateUrl: './comparator.component.html',
  styleUrls: ['./comparator.component.css'],
  providers: [ComparatorService, DocumentService],
})
export class ComparatorComponent implements OnInit {
  @Input() type: string;
  @Input('confId') config: number;
  @ViewChild('country', { read: ViewContainerRef, static: true })
  countryContainer: ViewContainerRef;
  @ViewChild('sector', { read: ViewContainerRef, static: true })
  sectorContainer: ViewContainerRef;
  @ViewChild('chartX', { static: true }) XElem: ElementRef;
  @ViewChild('chartY', { static: true }) YElem: ElementRef;
  @ViewChild('fVal', { static: true }) fValElem: ElementRef;
  @ViewChild('sVal', { static: true }) sValElem: ElementRef;

  cols: any[];
  types: SelectItem[];
  selectedTypes: string[] = [];
  rows: any[] = [];
  classicFinancialIndicators: SelectItemGroup[];
  bankingFinancialIndicators: SelectItemGroup[];
  insuranceFinancialIndicators: SelectItemGroup[];
  classicImpactDataIndicators: SelectItem[];
  bankingImpactDataIndicators: SelectItem[];
  insuranceImpactDataIndicators: SelectItem[];
  years: SelectItem[];
  reports: SelectItem[] = [];
  ind: string[][] = [];
  yrs: string[][] = [];
  reps: string[][] = [];
  draggedIndex: number;
  fValues: number[][] = [];
  sValues: number[][] = [];
  ratios: number[][] = [];
  diffs: number[][] = [];
  variations: number[][] = [];
  firstRowExpand: boolean = true;
  companies: any[] = [];
  selectedCompanies: any[] = [];
  filteredCompanies: any[] = [];
  financialSectors: string[] = [];
  selectedFinancialSectors: any;
  filteredFinancialSectors: any[] = [];
  countries: any[] = [];
  sectorsGICS: any[] = [];
  dbCompanies: any[] = [];
  dbCountries: any[] = [];
  dbSectors: any[] = [];
  dbFinancialSectors: any[] = [];
  dbFunds: any[] = [];
  selectedFunds: any[] = [];
  filteredFunds: any[] = [];
  finalFunds: any[] = [];
  funds: any[] = [];
  values: number[][] = [];
  selectedCountries: any[] = [];
  countryComponent: CustomTreeComponent;
  sectorComponent: CustomTreeComponent;
  selectedSectors: any[] = [];
  draggedColumn: number;
  xValues: any[] = [];
  yValues: any[] = [];
  showChart: boolean = false;
  xTitle: string;
  yTitle: string;
  dropBlock: boolean = true;
  xDropped: boolean = false;
  yDropped: boolean = false;
  Highcharts = Highcharts;
  chartConstructor = 'chart';
  chartOptions = {
    chart: {
      type: 'scatter',
      zoomType: 'xy',
    },
    title: {
      text: '',
    },
    xAxis: {
      title: {
        enabled: true,
        text: 'Height (cm)',
      },
      startOnTick: true,
      endOnTick: true,
      showLastLabel: true,
    },
    yAxis: {
      title: {
        text: 'Weight (kg)',
      },
    },
    legend: {
      layout: 'vertical',
      align: 'left',
      verticalAlign: 'top',
      x: 100,
      y: 70,
      floating: true,
      borderWidth: 1,
    },
    plotOptions: {
      scatter: {
        marker: {
          radius: 5,
          states: {
            hover: {
              enabled: true,
              lineColor: 'rgb(100,100,100)',
            },
          },
        },
        states: {
          hover: {
            marker: {
              enabled: false,
            },
          },
        },
        tooltip: {
          headerFormat: '<b>{series.name}</b><br>',
          pointFormat: '{point.x} cm, {point.y} kg',
        },
      },
    },
    series: [
      {
        name: 'Female',
        color: 'rgba(223, 83, 83, .5)',
        data: [],
      },
    ],
  };
  loadedCompanies: SelectItem[] = [];
  checkedCompanies: any[] = [];
  loadedFinancialSectors: SelectItem[] = [];
  checkedFinancialSectors: string[] = [];
  loadedFunds: SelectItem[] = [];
  checkedFunds: string[] = [];
  firstDraggedLabels: string[] = [];
  secondDraggedLabels: string[] = [];
  configName: string = '';
  displayConfig: boolean = false;
  sectorSearchArray: any[] = [];
  countrySearchArray: any[] = [];

  constructor(
    private comparatorService: ComparatorService,
    private componentFactoryResolver: ComponentFactoryResolver,
    private documentService: DocumentService,
    private cd: ChangeDetectorRef,
  ) {}

  ngOnInit() {
    this.comparatorService.getFinancialComparatorParams().subscribe((res) => {
      this.dbCompanies = res['companies'];
      res['companies'].map((company) => {
        let item: SelectItem = { label: '', value: '' };
        item.label = company.name;
        item.value = company.id;
        this.loadedCompanies.push(item);
      });
      this.countries = this.createCountryTree(res['countries']);
      this.insertCountryComponent();
      this.dbFinancialSectors = res['financialSector'];
      res['financialSector'].map((sector) => {
        let item: SelectItem = { label: '', value: '' };
        item.label = sector.value;
        item.value = sector.value;
        this.loadedFinancialSectors.push(item);
      });
      this.sectorsGICS = this.createSectorsTree(res['sectors']);
      this.insertSectorComponent();
      this.dbCountries = res['countries'];
      this.dbSectors = res['sectors'];
      res['financialType'].map((finType) => {
        let report: any = { label: '', value: '' };
        report.label = finType.value;
        report.value = finType.value;
        this.reports.push(report);
      });
      if (this.config != null) {
        this.loadConfiguration(this.config);
      }
    });
    this.documentService.getInvestorFunds().subscribe((res) => {
      this.dbFunds = res['results'];
      res['results'].map((fund) => {
        let item: SelectItem = { label: '', value: '' };
        item.label = fund.shortName;
        item.value = fund.id;
        this.loadedFunds.push(item);
      });
    });
    // this.comparatorService.getFinancialFunds('').subscribe(res => {
    //   this.dbFunds = res;
    //   res.map(fund => {
    //     let item: SelectItem = { label: '', value: '' };
    //     item.label = fund.name;
    //     item.value = fund.id;
    //     this.loadedFunds.push(item);
    //   });
    // });
    this.selectedTypes.push('');
    this.types = [
      { label: 'Indicator', value: 'indicator' },
      { label: 'Ratio', value: 'ratio' },
      { label: 'Difference', value: 'difference' },
      { label: 'Variation', value: 'variation' },
    ];
    this.cols = [{ header: 'Company', field: '' }];
    this.years = [
      { label: '2020', value: '2020' },
      { label: '2019', value: '2019' },
      { label: '2018', value: '2018' },
      { label: '2017', value: '2017' },
      { label: '2016', value: '2016' },
      { label: '2015', value: '2015' },
      { label: '2014', value: '2014' },
      { label: '2013', value: '2013' },
      { label: '2012', value: '2012' },
      { label: '2011', value: '2011' },
      { label: '2010', value: '2010' },
      { label: '2009', value: '2009' },
      { label: '2008', value: '2008' },
      { label: '2007', value: '2007' },
      { label: '2006', value: '2006' },
      { label: '2005', value: '2005' },
      { label: '2004', value: '2004' },
      { label: '2003', value: '2003' },
      { label: '2002', value: '2002' },
      { label: '2001', value: '2001' },
      { label: '2000', value: '2000' },
      { label: '1999', value: '1999' },
      { label: '1998', value: '1998' },
      { label: '1997', value: '1997' },
      { label: '1996', value: '1996' },
      { label: '1995', value: '1995' },
      { label: '1994', value: '1994' },
      { label: '1993', value: '1993' },
      { label: '1992', value: '1992' },
      { label: '1991', value: '1991' },
      { label: '1990', value: '1990' },
      { label: '1989', value: '1989' },
      { label: '1988', value: '1988' },
      { label: '1987', value: '1987' },
      { label: '1986', value: '1986' },
      { label: '1985', value: '1985' },
      { label: '1984', value: '1984' },
      { label: '1983', value: '1983' },
      { label: '1982', value: '1982' },
      { label: '1981', value: '1981' },
      { label: '1980', value: '1980' },
      { label: '1979', value: '1979' },
      { label: '1978', value: '1978' },
      { label: '1977', value: '1977' },
      { label: '1976', value: '1976' },
      { label: '1975', value: '1975' },
      { label: '1974', value: '1974' },
      { label: '1973', value: '1973' },
      { label: '1972', value: '1972' },
      { label: '1971', value: '1971' },
      { label: '1970', value: '1970' },
    ];
    this.classicFinancialIndicators = [
      {
        label: 'Assets',
        items: [
          { label: 'Cash equivalents', value: 'cashEquivalents' },
          { label: 'Financial assets', value: 'financialAssets' },
          { label: 'Fixed assets', value: 'fixedAssets' },
          { label: 'Intangible assets', value: 'intangibleAssets' },
          { label: 'Other current assets', value: 'otherCurrentAssets' },
          { label: 'Other non current assets', value: 'otherNonCurrentAssets' },
          { label: 'Receivables', value: 'receivables' },
          { label: 'Stocks', value: 'stocks' },
          { label: 'Tangible assets', value: 'tangibleAssets' },
          { label: 'Total assets', value: 'totalAssets' },
          { label: 'Total non current assets', value: 'totalNonCurrentAssets' },
        ],
      },
      {
        label: 'Shareholders funds',
        items: [
          { label: 'Share capital', value: 'shareCapital' },
          { label: 'Income surplus', value: 'incomeSurplus' },
          {
            label: 'Total shareholders funds',
            value: 'totalShareholdersFunds',
          },
          { label: 'Reserves', value: 'reserves' },
          { label: 'Net income of the period', value: 'netIncomeOfThePeriod' },
          {
            label: 'Non controlling interests',
            value: 'nonControllingInterests',
          },
        ],
      },
      {
        label: 'Liabilities',
        items: [
          { label: 'Long term loans', value: 'longTermLoans' },
          { label: 'Suppliers', value: 'suppliers' },
          {
            label: 'Other current liabilities',
            value: 'otherCurrentLiabilities',
          },
          {
            label: 'Overdraft and short term loans',
            value: 'overdraftAndShortTermLoans',
          },
          {
            label: 'Total shareholders funds liabilities',
            value: 'totalShareholdersFundsLiabilities',
          },
          { label: 'Provisions', value: 'provisions' },
          { label: 'Total liabilities', value: 'totalLiabilities' },
        ],
      },
      {
        label: 'Profit & Loss',
        items: [
          { label: 'Revenues', value: 'revenues' },
          { label: 'Changes in inventories', value: 'changesInInventories' },
          { label: 'Salaries', value: 'salaries' },
          { label: 'Ebitda', value: 'ebitda' },
          { label: 'Financial income', value: 'financialIncome' },
          { label: 'Ordinary gains', value: 'ordinaryGains' },
          { label: 'Minority interests', value: 'minorityInterests' },
          { label: 'Cost of goods sold', value: 'costOfGoods' },
          { label: 'Gross margin', value: 'grossMargin' },
          {
            label: 'Other operation expenses',
            value: 'otherOperationExpenses',
          },
          {
            label: 'Depreciation and amortization cost',
            value: 'depreciationAndAmortizationCost',
          },
          { label: 'Financial costs', value: 'financialCosts' },
          { label: 'Ordinary losses', value: 'ordinaryLosses' },
          { label: 'Profit before taxes', value: 'profitBeforeTaxes' },
          { label: 'Profit of the year', value: 'profitOfTheYear' },
          {
            label: 'Profit of the year after interests',
            value: 'profitOfTheYearAfterInterests',
          },
        ],
      },
      {
        label: 'Ratios',
        items: [
          { label: 'Debt to equity ratio', value: 'debtToEquityRatio' },
          { label: 'Ebitda margin', value: 'ebitdaMargin' },
          { label: 'Gross profit margin', value: 'grossProfitMargin' },
          { label: 'Net equity funds', value: 'netEquityFunds' },
          { label: 'Net debt', value: 'netDebt' },
          { label: 'Profit margin', value: 'profitMargin' },
          { label: 'Net debt ebitda', value: 'netDebtEbitda' },
          { label: 'Return on equity', value: 'returnOnEquity' },
          { label: 'Return on assets', value: 'returnOnAssets' },
          { label: 'Treasury', value: 'treasury' },
          { label: 'Treasury cash eq', value: 'treasuryCashEq' },
          { label: 'Taxes', value: 'taxes' },
          { label: 'Working capital', value: 'workingCapital' },
          { label: 'Working capital needs', value: 'workingCapitalNeeds' },
        ],
      },
    ];
    this.bankingFinancialIndicators = [
      {
        label: 'BS Indicators',
        items: [
          { label: 'Total assets', value: 'totalAssets' },
          { label: 'Gross loan portfolio', value: 'grossLoanPortfolio' },
          { label: 'Loss loan reserve', value: 'lossLoanReserve' },
          {
            label: 'International loans and lines',
            value: 'internationalLoansAndLines',
          },
          {
            label: 'Individual deposits and savings',
            value: 'individualDepositsAndSavings',
          },
          { label: 'Net equity', value: 'netEquity' },
          {
            label: 'Par 30 or non performing loans',
            value: 'parOrNonPerformingLoans',
          },
          { label: 'Net loan portfolio', value: 'netLoanPortfolio' },
          {
            label: 'Local institutional deposits,savings and loans',
            value: 'localInstitutionalDeposits',
          },
          {
            label: 'Off balance sheet guarantees',
            value: 'offBalanceSheetGuarantees',
          },
        ],
      },
      {
        label: 'P&L Indicators',
        items: [
          { label: 'Profit after taxes', value: 'profitAfterTaxes' },
          { label: 'Gross interest expense', value: 'grossInterestExpense' },
          { label: 'Net banking income', value: 'netBankingIncome' },
          { label: 'Cost of risk', value: 'costOfRisk' },
          { label: 'Gross interest income', value: 'grossInterestIncome' },
          { label: 'Net interest income', value: 'netInterestIncome' },
          { label: 'Operating expense', value: 'operatingExpense' },
        ],
      },
      {
        label: 'Portability & Compliance',
        items: [
          { label: 'Return on assets', value: 'returnOnAssets' },
          { label: 'Deposits', value: 'depositsLoans' },
          { label: 'Par 30 or npl', value: 'parOrNpl' },
          { label: 'Other banking income', value: 'otherBankingIncome' },
          {
            label: 'Cost of risk/net banking income',
            value: 'costOfRiskOrNetBankingIncome',
          },
          { label: 'Return on equity', value: 'returnOnEquity' },
          { label: 'CAR', value: 'car' },
          { label: 'Coverage ratio', value: 'coverageRatio' },
          { label: 'Cost to income ratio', value: 'costToIncomeRatio' },
        ],
      },
      {
        label: 'Operational Indicators',
        items: [
          { label: 'Number of lending rate', value: 'averageLendingRate' },
          {
            label: 'Number of outstanding loans',
            value: 'averageOfOutstandingLoans',
          },
          { label: 'Number of employees', value: 'averageOfEmployees' },
          { label: 'Number of cost of funding', value: 'averageCostOfFunding' },
          {
            label: 'Number of individual deposit and savings Accounts',
            value: 'averageOfIndividualDepositAndSavingsAccounts',
          },
          {
            label: 'Number of branches and outlets',
            value: 'averageOfBranchesAndOutlets',
          },
        ],
      },
      {
        label: 'Technical assistance and grants',
        items: [
          {
            label: 'Grants received through holding',
            value: 'grantsReceivedThroughHolding',
          },
          {
            label: 'Grants received directly by company',
            value: 'grantsReceivedDirectlyByCompany',
          },
          {
            label: 'Total cost of technical assistance',
            value: 'totalCostOfTechnicalAssistance',
          },
          {
            label: 'Technical assistance coverage by grants',
            value: 'technicalAssistanceCoverageByGrants',
          },
        ],
      },
    ];
    this.insuranceFinancialIndicators = [
      {
        label: 'P&L Indicators',
        items: [
          { label: 'Gross premiums', value: 'grossPremiums' },
          { label: 'Claims', value: 'claims' },
          {
            label: 'Increase in provisions for claims',
            value: 'increaseInProvisionsForClaims',
          },
          { label: 'Reinsurance balance', value: 'reinsuranceBalance' },
          { label: 'Operating costs', value: 'operatingCosts' },
          { label: 'Operating income', value: 'operatingIncome' },
          { label: 'Net premiums', value: 'netPremiums' },
          { label: 'Paid claims', value: 'paidClaims' },
          { label: 'Distribution fees', value: 'distributionFees' },
          { label: 'Net technical margin', value: 'netTechnicalMargin' },
          { label: 'Net financial revenues', value: 'netFinancialRevenues' },
          { label: 'Net result', value: 'netResult' },
        ],
      },
      {
        label: 'Balance sheet Indicators',
        items: [
          { label: 'Equity', value: 'equity' },
          { label: 'Reserves', value: 'reserves' },
          {
            label: 'Underwriting liabilities',
            value: 'underwritingLiabilities',
          },
          { label: 'Share capital', value: 'shareCapital' },
          { label: 'Placements', value: 'placements' },
          { label: 'RoE', value: 'roe' },
          { label: 'Claims to premiums', value: 'claimsToPremiums' },
        ],
      },
      {
        label: 'Ratios',
        items: [
          { label: 'RoE', value: 'roe' },
          { label: 'Claims to premiums', value: 'claimsToPremiums' },
          { label: 'Ratio operating costs', value: 'ratioOperatingCosts' },
          { label: 'Reinsurance ceded', value: 'reinsuranceCeded' },
          { label: 'Return on placements', value: 'returnOnPlacements' },
          { label: 'Premiums growth', value: 'premiumsGrowth' },
          {
            label: 'Ratios distribution fees',
            value: 'ratiosDistributionFees',
          },
          { label: 'Combined ratio', value: 'combinedRatio' },
          { label: 'Share of reinsurers', value: 'shareOfReinsurers' },
        ],
      },
      {
        label: 'Predential indicators',
        items: [
          { label: 'Solvency margin', value: 'solvencyMargin' },
          {
            label: 'Underwriting liabilities coverage',
            value: 'underwritingLiabilitiesCoverage',
          },
        ],
      },
    ];
    this.classicImpactDataIndicators = [
      {
        label: 'Amount invested in training',
        value: 'amountInvestedInTraining',
      },
      { label: 'Amount of wages paid', value: 'amountOfWagesPaid' },
      { label: 'Average annual salary', value: 'averageAnnualSalary' },
      { label: 'Exports', value: 'exports' },
      { label: 'Imports', value: 'imports' },
      {
        label: 'Number of employees received training',
        value: 'numberOfEmployeesReceivedTraining',
      },
      { label: 'Number of direct jobs', value: 'numberOfDirectJobs' },
      { label: 'Number of permanent jobs', value: 'numberOfPermanentJobs' },
      {
        label: 'Number of part time seasonal jobs',
        value: 'numberOfPartTimeSeasonalJobs',
      },
      { label: 'Number of women employed', value: 'numberOfWomenEmployed' },
      { label: 'Number of management jobs', value: 'numberOfManagementJobs' },
      {
        label: 'Number of women holding managerial positions',
        value: 'numberWomenHoldingManagerialPositions',
      },
      {
        label: 'Number of women board company',
        value: 'numberOfWomenBoardCompany',
      },
      {
        label: 'Number of employees aged greater than fifty',
        value: 'numberEmployeesAgedGTFifty',
      },
      {
        label: 'Number of employees aged less than thirty',
        value: 'numberEmployeesAgedLTThirty',
      },
      { label: 'Number of dismissals', value: 'numberOfDismissals' },
      {
        label: 'Taxes and other payments government',
        value: 'taxesAndOtherPaymentsGovernment',
      },
      { label: 'Corporate taxes', value: 'corporateTaxes' },
    ];
    this.bankingImpactDataIndicators = [
      { label: 'Agricultural activities', value: 'agriculturalActivities' },
      { label: 'Consumption', value: 'consumption' },
      { label: 'full time wages', value: 'fullTimeWages' },
      { label: 'full time wages female', value: 'fullTimeWagesFemale' },
      {
        label: 'Industry and manufacturing',
        value: 'industryAndManufacturing',
      },
      { label: 'Income taxes', value: 'incomeTaxes' },
      { label: 'Infrastructure', value: 'infrastructure' },
      {
        label: 'Loans disbursed during year',
        value: 'loansDisbursedDuringYear',
      },
      { label: 'Loan portfolio women', value: 'loanPortfolioWomen' },
      { label: 'Loan portfolio men', value: 'loanPortfolioMen' },
      {
        label: 'List of certifications and endorsements',
        value: 'listOfCertificationsAndEndorsements',
      },
      {
        label: 'List of memberships and partnerships',
        value: 'listOfMembershipsAndPartnerships',
      },
      { label: 'Net loan portfolio', value: 'netLoanportfolio' },
      { label: 'Number of branches', value: 'numberOfBranches' },
      {
        label: 'Number of branches outside capital city',
        value: 'numberOfBranchesOutsideCapitalCity',
      },
      {
        label: 'Number of full time employees',
        value: 'numberOfFullTimeEmployees',
      },
      {
        label: 'Number of temporary employees',
        value: 'numberOfTemporaryEmployees',
      },
      {
        label: 'Number of full time female employees',
        value: 'numberOfFullTimeFemaleEmployees',
      },
      {
        label: 'Number of temporary female employees',
        value: 'numberOfTemporaryFemaleEmployees',
      },
      {
        label: 'Number of jobs created during year',
        value: 'numberOfJobsCeatedDuringYear',
      },
      {
        label: 'Number of employees trained',
        value: 'numberOfEmployeesTrained',
      },
      { label: 'Number of departures', value: 'numberOfDepartures' },
      { label: 'Other taxes paid locally', value: 'otherTaxesPaidLocally' },
      {
        label: 'Percentage of loans disbursed within twelve days',
        value: 'percentageOfLoansDisbursedWithinTwelveDays',
      },
      { label: 'Percentage', value: 'percentage' },
      { label: 'Rural', value: 'rural' },
      { label: 'Services', value: 'services' },
      { label: 'Total salaries paid', value: 'totalSalariesPaid' },
      { label: 'Total loan portfolio', value: 'totalLoanPortfolio' },
      {
        label: 'Total housing loan portfolio',
        value: 'totalHousingLoanPortfolio',
      },
      {
        label: 'Total consumer loan portfolio',
        value: 'totalConsumerLoanPortfolio',
      },
      {
        label: 'Total micro entreprises loan portfolio',
        value: 'totalMicroentreprisesLoanPortfolio',
      },
      {
        label: 'Total small entreprises loan portfolio',
        value: 'totalSmallEntreprisesLoanPortfolio',
      },
      {
        label: 'Total medium entreprises loan portfolio',
        value: 'totalMediumEntreprisesLoanPortfolio',
      },
      {
        label: 'Total Corporate Loan Portfolio',
        value: 'totalCorporateLoanPortfolio',
      },
      {
        label: 'Total loan portfolio governments',
        value: 'totalLoanPortfolioGovernments',
      },
      {
        label: 'Total loan portfolio financial insitutions',
        value: 'totalLoanPortfolioFinancialInsitutions',
      },
      { label: 'Training expense', value: 'trainingExpense' },
      { label: 'Urban', value: 'urban' },
    ];
    this.insuranceImpactDataIndicators = [
      { label: 'Breakdown public', value: 'breakdownPublic' },
      { label: 'Breakdown banks', value: 'breakdownBanks' },
      { label: 'Breakdown insurance', value: 'breakdownInsurance' },
      { label: 'Breakdown communication', value: 'breakdownCommunication' },
      { label: 'Breakdown real estate', value: 'breakdownRealEstate' },
      {
        label: 'Breakdown other placements',
        value: 'breakdownOtherPlacements',
      },
      {
        label: 'Claims paid life individuals',
        value: 'claimsPaidLifeIndividuals',
      },
      {
        label: 'Claims paid life collective',
        value: 'claimsPaidLifeCollective',
      },
      {
        label: 'Claims paid non life individuals',
        value: 'claimsPaidNonLifeIndividuals',
      },
      {
        label: 'Claims paid non life corporates',
        value: 'claimsPaidNonLifeCorporates',
      },
      { label: 'Full time wages', value: 'fullTimeWages' },
      { label: 'Full time wages for female', value: 'fullTimeWagesForFemale' },
      {
        label: 'Gross premiums life individuals',
        value: 'grossPremiumsLifeIndividuals',
      },
      {
        label: 'Gross premiums life corporates',
        value: 'grossPremiumsLifeCorporates',
      },
      {
        label: 'Gross premiums non life individuals',
        value: 'grossPremiumsNonLifeIndividuals',
      },
      {
        label: 'Gross premiums non life corporates',
        value: 'grossPremiumsNonLifeCorporates',
      },
      { label: 'Gross premiums women', value: 'grossPremiumsWomen' },
      { label: 'Gross premiums men', value: 'grossPremiumsMen' },
      { label: 'Gross premiums rural', value: 'grossPremiumsRural' },
      { label: 'Gross premiums urban', value: 'grossPremiumsUrban' },
      { label: 'Income taxes', value: 'incomeTaxes' },
      { label: 'Number of inhouse branches', value: 'numberOfInhouseBranches' },
      {
        label: 'Number of branches of brokers',
        value: 'numberOfBranchesOfBrokers',
      },
      {
        label: 'Number of branches outside capital city',
        value: 'numberOfBranchesOutsideCapitalCity',
      },
      {
        label: 'Number of full time employees',
        value: 'numberOfFullTimeEmployees',
      },
      {
        label: 'Number of temporary employees',
        value: 'numberOfTemporaryEmployees',
      },
      {
        label: 'Number of full time female employees',
        value: 'numberOfFullTimeFemaleEmployees',
      },
      {
        label: 'Number of temporary female employees',
        value: 'numberOfTemporaryFemaleEmployees',
      },
      {
        label: 'Number of jobs created during year',
        value: 'numberOfJobsCreatedDuringYear',
      },
      { label: 'Number of departures', value: 'numberOfDepartures' },
      {
        label: 'Number of employees trained',
        value: 'numberOfEmployeesTrained',
      },
      { label: 'Other taxes paid locally', value: 'otherTaxesPaidLocally' },
      { label: 'Percentage', value: 'percentage' },
      {
        label: 'Percentage of claims reimbursed',
        value: 'percentageOfClaimsReimbursed',
      },
      { label: 'Total salaries paid', value: 'totalSalariesPaid' },
      { label: 'Training expense', value: 'trainingExpense' },
      { label: 'Total gross premiums', value: 'totalGrossPremiums' },
    ];
  }

  insertCountryComponent() {
    this.countryContainer.detach();
    const factory = this.componentFactoryResolver.resolveComponentFactory(CustomTreeComponent);
    const component = factory.create(this.countryContainer.parentInjector);
    component.instance.countryDatas = this.countries;
    component.instance.searchArray = this.countrySearchArray;
    this.countryComponent = component.instance;
    this.countryContainer.insert(component.hostView);
    component.instance.valueChange.subscribe((res) => {
      this.selectedCountries = res;
    });
  }

  insertSectorComponent() {
    this.sectorContainer.detach();
    const factory = this.componentFactoryResolver.resolveComponentFactory(CustomTreeComponent);
    const component = factory.create(this.sectorContainer.parentInjector);
    component.instance.countryDatas = this.sectorsGICS;
    component.instance.searchArray = this.sectorSearchArray;
    this.sectorComponent = component.instance;
    this.sectorContainer.insert(component.hostView);
    component.instance.valueChange.subscribe((res) => {
      this.selectedSectors = res;
    });
  }

  createCountryTree(data): any[] {
    let tree: any[] = [];
    data.map((region) => {
      let parent: any = { label: '' };
      parent.label = region.name;
      if (region.subRegions.length != 0) {
        parent.children = [];
        region.subRegions.map((subRegion) => {
          let child: any = { label: '' };
          child.label = subRegion.name;
          if (subRegion.countries.length != 0) {
            child.children = [];
            subRegion.countries.map((cntry) => {
              let cntryChild: any = { label: '' };
              cntryChild.label = cntry.name;
              child.children.push(cntryChild);
              this.countrySearchArray.push(cntryChild);
            });
          }
          parent.children.push(child);
          this.countrySearchArray.push(child);
        });
      }
      tree.push(parent);
      this.countrySearchArray.push(parent);
    });
    return tree;
  }

  createSectorsTree(data): any[] {
    let tree: any[] = [];
    data.map((sect) => {
      let parent: any = { label: '' };
      parent.label = sect.name;
      if (sect.groupIdustries.length != 0) {
        parent.children = [];
        sect.groupIdustries.map((subSect) => {
          let child: any = { label: '' };
          child.label = subSect.name;
          if (subSect.industries.length != 0) {
            child.children = [];
            subSect.industries.map((sector) => {
              let c: any = { label: '' };
              c.label = sector.name;
              if (sector.subIdustries.length != 0) {
                c.children = [];
                sector.subIdustries.map((sect) => {
                  let ch: any = { label: '' };
                  ch.label = sect.name;
                  c.children.push(ch);
                  this.sectorSearchArray.push(ch);
                });
              }
              child.children.push(c);
              this.sectorSearchArray.push(c);
            });
          }
          parent.children.push(child);
          this.sectorSearchArray.push(child);
        });
      }
      tree.push(parent);
      this.sectorSearchArray.push(parent);
    });
    return tree;
  }

  addColumn() {
    let column: any = { header: null, field: '' };
    if (this.getNbofIndicatorColumns() < 2) {
      this.types[1].disabled = true;
      this.types[2].disabled = true;
      this.types[3].disabled = true;
    } else {
      this.types[1].disabled = false;
      this.types[2].disabled = false;
      this.types[3].disabled = false;
    }
    this.cols.push(column);
    if (this.cols.length < 3) {
      for (let i = 0; i < this.rows.length; i += 1) {
        this.ind[i] = [];
        this.yrs[i] = [];
        this.reps[i] = [];
      }
    }
  }

  getNbofIndicatorColumns(): number {
    let nb: number = 0;
    this.selectedTypes
      .filter((col) => col == 'indicator')
      .map((column) => {
        nb += 1;
      });
    return nb;
  }

  allowDrop(ev) {
    ev.preventDefault();
  }

  drag(ev, i) {
    ev.dataTransfer.setData('text', ev.target.id);
    this.draggedColumn = i;
  }

  drop(ev) {
    ev.preventDefault();
    let data = ev.dataTransfer.getData('text');
    let nodeCopy = <HTMLScriptElement>document.getElementById(data).cloneNode(true);
    let row: number = Number(nodeCopy.id.substring(0, nodeCopy.id.indexOf('drag')).match(/\d+$/));
    let column: number = Number(nodeCopy.id.substring(nodeCopy.id.indexOf('g'), nodeCopy.id.length).match(/\d+$/));
    let aux: string = ev.target.id.substring(0, ev.target.id.indexOf('Val') - 1);
    let targetRow: number = Number(aux.match(/\d+$/));
    let targetColumn: number = Number(
      ev.target.id.substring(nodeCopy.id.indexOf('l'), ev.target.id.length).match(/\d+$/),
    );
    nodeCopy.id = ev.target.id;

    if (ev.target.childNodes[0] != null) {
      ev.target.removeChild(ev.target.childNodes[0]);
    }
    if (this.type == 'financial') {
      nodeCopy.innerHTML = `${this.ind[row][column]}-${this.yrs[row][column]}-${this.reps[row][column]}`;
    } else {
      nodeCopy.innerHTML = `${this.ind[row][column]}-${this.yrs[row][column]}`;
    }
    ev.target.appendChild(nodeCopy);

    if (ev.target.id.includes('fVal')) {
      if (this.type == 'financial') {
        this.firstDraggedLabels[
          targetColumn
        ] = `${this.ind[row][column]}-${this.yrs[row][column]}-${this.reps[row][column]}`;
      } else {
        this.firstDraggedLabels[targetColumn] = `${this.ind[row][column]}-${this.yrs[row][column]}`;
      }
    }
    if (ev.target.id.includes('sVal')) {
      if (this.type == 'financial') {
        this.secondDraggedLabels[
          targetColumn
        ] = `${this.ind[row][column]}-${this.yrs[row][column]}-${this.reps[row][column]}`;
      } else {
        this.secondDraggedLabels[targetColumn] = `${this.ind[row][column]}-${this.yrs[row][column]}`;
      }
    }

    if (ev.target.id.includes('fVal')) {
      this.rows.map((r) => {
        if (r.id != null) {
          let index: number = this.rows.indexOf(r);
          if (this.fValues[index] == undefined) {
            this.fValues[index] = [];
          }
          if (this.values[index][column] != null) {
            this.fValues[index][targetColumn] = this.values[index][column];
          } else {
            this.fValues[index][targetColumn] = null;
          }
        }
      });
    }
    if (ev.target.id.includes('sVal')) {
      this.rows.map((r) => {
        if (r.id != null) {
          let index: number = this.rows.indexOf(r);
          if (this.sValues[index] == undefined) {
            this.sValues[index] = [];
          }
          if (this.values[index][column] != null) {
            this.sValues[index][targetColumn] = this.values[index][column];
          } else {
            this.sValues[index][targetColumn] = null;
          }
        }
      });
    }
    this.rows.map((r) => {
      if (r.id != null) {
        let index: number = this.rows.indexOf(r);
        if (this.fValues[index] != undefined && this.sValues[index] != undefined) {
          if (this.fValues[index][targetColumn] != null && this.sValues[index][targetColumn] != null) {
            if (this.selectedTypes[targetColumn] == 'ratio') {
              this.ratios[index][targetColumn] = this.sValues[index][targetColumn] / this.fValues[index][targetColumn];
            }
            if (this.selectedTypes[targetColumn] == 'difference') {
              this.diffs[index][targetColumn] = this.sValues[index][targetColumn] - this.fValues[index][targetColumn];
            }
            if (this.selectedTypes[targetColumn] == 'variation') {
              this.variations[index][targetColumn] =
                ((this.sValues[index][targetColumn] - this.fValues[index][targetColumn]) /
                  this.fValues[index][targetColumn]) *
                100;
            }
          } else {
            if (this.selectedTypes[targetColumn] == 'ratio') {
              this.ratios[index][targetColumn] = null;
            }
            if (this.selectedTypes[targetColumn] == 'difference') {
              this.diffs[index][targetColumn] = null;
            }
            if (this.selectedTypes[targetColumn] == 'variation') {
              this.variations[index][targetColumn] = null;
            }
          }
        }
      }
    });
  }

  onTypeChange(index) {
    if (this.getNbofIndicatorColumns() < 2) {
      this.types[1].disabled = true;
      this.types[2].disabled = true;
      this.types[3].disabled = true;
    } else {
      this.types[1].disabled = false;
      this.types[2].disabled = false;
      this.types[3].disabled = false;
    }
    for (let i = 0; i < this.rows.length; i += 1) {
      if (this.fValues[i] != undefined && this.sValues[i] != undefined) {
        if (this.fValues[i][index] != null && this.sValues[i][index] != null) {
          if (this.selectedTypes[index] == 'ratio') {
            this.ratios[i][index] = this.sValues[i][index] / this.fValues[i][index];
          }
          if (this.selectedTypes[index] == 'difference') {
            this.diffs[i][index] = this.sValues[i][index] - this.fValues[i][index];
          }
          if (this.selectedTypes[index] == 'variation') {
            this.variations[i][index] =
              ((this.sValues[i][index] - this.fValues[i][index]) / this.fValues[i][index]) * 100;
          }
        }
      }
    }
    for (let i = 0; i < this.rows.length; i += 1) {
      if (this.ratios[i] == undefined) {
        this.ratios[i] = [];
      }
      if (this.diffs[i] == undefined) {
        this.diffs[i] = [];
      }
      if (this.variations[i] == undefined) {
        this.variations[i] = [];
      }
    }
    for (let i = 0; i < this.rows.length; i += 1) {
      if (this.values[i] == undefined) {
        this.values[i] = [];
      }
    }
  }

  filterCompany(event) {
    let aux: any[] = [];
    this.loadedCompanies
      .filter((comp) => comp.label.toLowerCase().includes(event.query.toLowerCase()))
      .map((company) => {
        aux.push(company);
      });
    this.filteredCompanies = [...aux];
  }

  filterFinancialSectors(event) {
    let aux: any[] = [];
    this.loadedFinancialSectors
      .filter((sect) => sect.label.toLowerCase().includes(event.query.toLowerCase()))
      .map((sector) => {
        aux.push(sector);
      });
    this.filteredFinancialSectors = [...aux];
  }

  getCountryId(country: string): number {
    let id: number;
    this.dbCountries.map((reg) => {
      if (reg.name == country) {
        id = reg.id;
      } else {
        if (reg.subRegions.length != 0) {
          reg.subRegions.map((subReg) => {
            if (subReg.name == country) {
              id = subReg.id;
            } else {
              if (subReg.countries.length != 0) {
                subReg.countries.filter((cntry) => cntry.name == country).map((rescntry) => (id = rescntry.id));
              }
            }
          });
        }
      }
    });
    return id;
  }

  getCountryById(id: number): any {
    let res: any;
    this.dbCountries.map((reg) => {
      if (reg.id == id) {
        res = reg;
      } else {
        if (reg.subRegions.length != 0) {
          reg.subRegions.map((subReg) => {
            if (subReg.id == id) {
              res = subReg;
            } else {
              if (subReg.countries.length != 0) {
                subReg.countries.filter((cntry) => cntry.id == id).map((rescntry) => (res = rescntry));
              }
            }
          });
        }
      }
    });
    return res;
  }

  getSectorId(sector: string): number {
    let id: number;
    this.dbSectors.map((sect) => {
      if (sect.name == sector) {
        id = sect.id;
      } else {
        if (sect.groupIdustries.length != 0) {
          sect.groupIdustries.map((grp) => {
            if (grp.name == sector) {
              id = grp.id;
            } else {
              if (grp.industries.length != 0) {
                grp.industries.map((indus) => {
                  if (indus.name == sector) {
                    id = indus.id;
                  } else {
                    if (indus.subIdustries.length != 0) {
                      indus.subIdustries.map((subIndus) => {
                        if (subIndus.name == sector) {
                          id = subIndus.id;
                        }
                      });
                    }
                  }
                });
              }
            }
          });
        }
      }
    });
    return id;
  }

  getSectorNode(id: number): any {
    let res: any;
    this.dbSectors.map((sect) => {
      if (sect.id == id) {
        res = sect;
      } else {
        if (sect.groupIdustries.length != 0) {
          sect.groupIdustries.map((grp) => {
            if (grp.id == id) {
              res = grp;
            } else {
              if (grp.industries.length != 0) {
                grp.industries.map((indus) => {
                  if (indus.id == id) {
                    res = indus;
                  } else {
                    if (indus.subIdustries.length != 0) {
                      indus.subIdustries.map((subIndus) => {
                        if (subIndus.id == id) {
                          res = subIndus;
                        }
                      });
                    }
                  }
                });
              }
            }
          });
        }
      }
    });
    return res;
  }

  getComparatorCompanies() {
    console.log(this.checkedCompanies);
    console.log(this.selectedFunds);
    console.log(this.selectedFinancialSectors);
    this.selectedTypes = [];
    this.rows = [];
    this.cols = [{ header: 'Company', field: '' }];
    let row: any = { value: '', type: '', id: null };
    row.type = this.selectedFinancialSectors.value.toLowerCase();
    this.rows.push(row);
    for (let i = 0; i < 3; i++) {
      let column: any = { header: null, field: '' };
      this.cols.push(column);
    }
    let analysis: FinancialAnalysis = new FinancialAnalysis();
    // if (this.selectedCompanies.length != 0) {
    //   this.selectedCompanies.map(company => {
    //     analysis.companies.push(company.id);
    //   });
    // }
    if (this.selectedCountries.length != 0) {
      this.selectedCountries.map((country) => {
        let id: number = this.getCountryId(country.label);
        analysis.countries.push(id);
      });
    }
    if (this.checkedCompanies.length != 0) {
      this.checkedCompanies.map((company) => {
        analysis.companies.push(company.value);
      });
    }
    // if (this.selectedFinancialSectors.length != 0) {
    //   this.selectedFinancialSectors.map(sector => { analysis.financialSector.push(sector) });
    // }
    analysis.financialSector.push(this.selectedFinancialSectors.value);
    // if (this.checkedFinancialSectors.length != 0) {
    //   this.checkedFinancialSectors.map(sector => { analysis.financialSector.push(sector) });
    // }
    if (this.selectedSectors.length != 0) {
      this.selectedSectors.map((sector) => {
        let id: number = this.getSectorId(sector);
        analysis.sectors.push(id);
      });
    }
    // if (this.selectedFunds.length != 0) {
    //   this.selectedFunds.map(fund => {
    //     analysis.funds.push(fund.id);
    //   });
    // }
    if (this.selectedFunds.length != 0) {
      this.selectedFunds.map((fund) => {
        analysis.funds.push(fund.value);
      });
    }
    this.comparatorService.getFinancialComparatorCompanies(analysis).subscribe((res) => {
      res.map((comp) => {
        let row: any = { value: '', type: '', id: '' };
        row.id = comp.id;
        row.value = comp.name;
        row.type = comp.sector.toLowerCase();
        this.rows.push(row);
      });
      for (let i = 0; i < this.rows.length; i += 1) {
        this.ind[i] = [];
        this.yrs[i] = [];
        this.reps[i] = [];
        this.values[i] = [];
      }
      this.selectedTypes[1] = 'indicator';
      this.selectedTypes[2] = 'indicator';
    });
    this.values = [];
    this.fValues = [];
    this.sValues = [];
    this.ind = [];
    this.yrs = [];
    this.reps = [];
    this.ratios = [];
    this.diffs = [];
    this.variations = [];
    this.initializeChartFielset();
    this.firstRowExpand = true;
  }

  filterFunds(event) {
    let aux: any[] = [];
    this.loadedFunds
      .filter((fund) => fund.label.toLowerCase().includes(event.query.toLowerCase()))
      .map((filteredFund) => {
        aux.push(filteredFund);
      });
    this.finalFunds = [...aux];
  }

  getFunds(word: string) {
    this.funds = [];
    this.comparatorService.getFinancialFunds(word).subscribe((res) => {
      this.funds = [...res];
    });
  }

  reset() {
    this.countryComponent.countries = [];
    if (this.selectedCountries.length != 0) {
      this.selectedCountries.map((country) => {
        this.countryComponent.unselectNode(country.label, this.countryComponent.countryDatas);
      });
    }
    this.sectorComponent.countries = [];
    if (this.selectedSectors.length != 0) {
      this.selectedSectors.map((sect) => {
        this.sectorComponent.unselectNode(sect, this.sectorComponent.countryDatas);
      });
    }
    // this.selectedCompanies = [];
    this.checkedCompanies = [];
    this.selectedFinancialSectors = [];
    this.selectedFunds = [];
  }

  onFinancialOptionChanged(row, column, field) {
    if (field == 'indicator') {
      if (this.yrs[row][column] != undefined && this.reps[row][column] != undefined) {
        let y: number = Number(this.yrs[row][column].match(/\d+$/));
        if (this.rows[row].type == 'classic') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.comparatorService
                .getComparatorClassicFinancial(this.rows[rowIndex].id, y, this.reps[row][column])
                .subscribe((res) => {
                  if (res != null) {
                    this.values[rowIndex][column] = res[this.ind[row][column]];
                  } else {
                    this.values[rowIndex][column] = null;
                  }
                });
            }
          });
        } else if (this.rows[row].type == 'banking') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.comparatorService
                .getComparatorBankingFinancial(this.rows[rowIndex].id, y, this.reps[row][column])
                .subscribe((res) => {
                  if (res != null) {
                    this.values[rowIndex][column] = res[this.ind[row][column]];
                  } else {
                    this.values[rowIndex][column] = null;
                  }
                });
            }
          });
        } else if (this.rows[row].type == 'insurance') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.comparatorService
                .getComparatorInsuranceFinancial(this.rows[rowIndex].id, y, this.reps[row][column])
                .subscribe((res) => {
                  if (res != null) {
                    this.values[rowIndex][column] = res[this.ind[row][column]];
                  } else {
                    this.values[rowIndex][column] = null;
                  }
                });
            }
          });
        }
      }
    } else if (field == 'year') {
      if (this.ind[row][column] != undefined && this.reps[row][column] != undefined) {
        let y: number = Number(this.yrs[row][column].match(/\d+$/));
        if (this.rows[row].type == 'classic') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.comparatorService
                .getComparatorClassicFinancial(this.rows[rowIndex].id, y, this.reps[row][column])
                .subscribe((res) => {
                  if (res != null) {
                    this.values[rowIndex][column] = res[this.ind[row][column]];
                  } else {
                    this.values[rowIndex][column] = null;
                  }
                });
            }
          });
        } else if (this.rows[row].type == 'banking') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.comparatorService
                .getComparatorBankingFinancial(this.rows[rowIndex].id, y, this.reps[row][column])
                .subscribe((res) => {
                  if (res != null) {
                    this.values[rowIndex][column] = res[this.ind[row][column]];
                  } else {
                    this.values[rowIndex][column] = null;
                  }
                });
            }
          });
        } else if (this.rows[row].type == 'insurance') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.comparatorService
                .getComparatorInsuranceFinancial(this.rows[rowIndex].id, y, this.reps[row][column])
                .subscribe((res) => {
                  if (res != null) {
                    this.values[rowIndex][column] = res[this.ind[row][column]];
                  } else {
                    this.values[rowIndex][column] = null;
                  }
                });
            }
          });
        }
      }
    } else if (field == 'report') {
      if (this.ind[row][column] != undefined && this.yrs[row][column] != undefined) {
        let y: number = Number(this.yrs[row][column].match(/\d+$/));
        if (this.rows[row].type == 'classic') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.comparatorService
                .getComparatorClassicFinancial(this.rows[rowIndex].id, y, this.reps[row][column])
                .subscribe((res) => {
                  if (res != null) {
                    this.values[rowIndex][column] = res[this.ind[row][column]];
                  } else {
                    this.values[rowIndex][column] = null;
                  }
                });
            }
          });
        } else if (this.rows[row].type == 'banking') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.comparatorService
                .getComparatorBankingFinancial(this.rows[rowIndex].id, y, this.reps[row][column])
                .subscribe((res) => {
                  if (res != null) {
                    this.values[rowIndex][column] = res[this.ind[row][column]];
                  } else {
                    this.values[rowIndex][column] = null;
                  }
                });
            }
          });
        } else if (this.rows[row].type == 'insurance') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.comparatorService
                .getComparatorInsuranceFinancial(this.rows[rowIndex].id, y, this.reps[row][column])
                .subscribe((res) => {
                  if (res != null) {
                    this.values[rowIndex][column] = res[this.ind[row][column]];
                  } else {
                    this.values[rowIndex][column] = null;
                  }
                });
            }
          });
        }
      }
    }
  }

  onImpactDataOptionChanged(row, column, field) {
    if (field == 'indicator') {
      if (this.yrs[row][column] != undefined) {
        let y: number = Number(this.yrs[row][column].match(/\d+$/));
        if (this.rows[row].type == 'classic') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.comparatorService.getComparatorClassicImpact(this.rows[rowIndex].id, y).subscribe((res) => {
                if (res != null) {
                  this.values[rowIndex][column] = res[this.ind[row][column]];
                } else {
                  this.values[rowIndex][column] = null;
                }
              });
            }
          });
        } else if (this.rows[row].type == 'banking') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.comparatorService.getComparatorBankingImpact(this.rows[rowIndex].id, y).subscribe((res) => {
                if (res != null) {
                  this.values[rowIndex][column] = res[this.ind[row][column]];
                } else {
                  this.values[rowIndex][column] = null;
                }
              });
            }
          });
        } else if (this.rows[row].type == 'insurance') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.comparatorService.getComparatorInsuranceImpact(this.rows[rowIndex].id, y).subscribe((res) => {
                if (res != null) {
                  this.values[rowIndex][column] = res[this.ind[row][column]];
                } else {
                  this.values[rowIndex][column] = null;
                }
              });
            }
          });
        }
      }
    } else if (field == 'year') {
      if (this.ind[row][column] != undefined) {
        let y: number = Number(this.yrs[row][column].match(/\d+$/));
        if (this.rows[row].type == 'classic') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.comparatorService.getComparatorClassicImpact(this.rows[rowIndex].id, y).subscribe((res) => {
                if (res != null) {
                  this.values[rowIndex][column] = res[this.ind[row][column]];
                } else {
                  this.values[rowIndex][column] = null;
                }
              });
            }
          });
        } else if (this.rows[row].type == 'banking') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.comparatorService.getComparatorBankingImpact(this.rows[rowIndex].id, y).subscribe((res) => {
                if (res != null) {
                  this.values[rowIndex][column] = res[this.ind[row][column]];
                } else {
                  this.values[rowIndex][column] = null;
                }
              });
            }
          });
        } else if (this.rows[row].type == 'insurance') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.comparatorService.getComparatorInsuranceImpact(this.rows[rowIndex].id, y).subscribe((res) => {
                if (res != null) {
                  this.values[rowIndex][column] = res[this.ind[row][column]];
                } else {
                  this.values[rowIndex][column] = null;
                }
              });
            }
          });
        }
      }
    }
  }

  dropAxe(event) {
    event.preventDefault();
    if (event.target.id == 'AxeX') {
      if (this.type == 'financial') {
        if (this.selectedTypes[this.draggedColumn] != 'indicator') {
          this.XElem.nativeElement.lastChild.innerText = this.selectedTypes[this.draggedColumn];
        } else {
          this.XElem.nativeElement.lastChild.innerText = `${this.ind[0][this.draggedColumn]}-${
            this.yrs[0][this.draggedColumn]
          }-${this.reps[0][this.draggedColumn]}`;
        }
      } else {
        if (this.selectedTypes[this.draggedColumn] != 'indicator') {
          this.XElem.nativeElement.lastChild.innerText = this.selectedTypes[this.draggedColumn];
        } else {
          this.XElem.nativeElement.lastChild.innerText = `${this.ind[0][this.draggedColumn]}-${
            this.yrs[0][this.draggedColumn]
          }`;
        }
      }
      this.xDropped = true;
    } else {
      if (this.type == 'financial') {
        if (this.selectedTypes[this.draggedColumn] != 'indicator') {
          this.YElem.nativeElement.lastChild.innerText = this.selectedTypes[this.draggedColumn];
        } else {
          this.YElem.nativeElement.lastChild.innerText = `${this.ind[0][this.draggedColumn]}-${
            this.yrs[0][this.draggedColumn]
          }-${this.reps[0][this.draggedColumn]}`;
        }
      } else {
        if (this.selectedTypes[this.draggedColumn] != 'indicator') {
          this.YElem.nativeElement.lastChild.innerText = this.selectedTypes[this.draggedColumn];
        } else {
          this.YElem.nativeElement.lastChild.innerText = `${this.ind[0][this.draggedColumn]}-${
            this.yrs[0][this.draggedColumn]
          }`;
        }
      }
      this.yDropped = true;
    }

    if (event.target.id == 'AxeX') {
      this.xValues = [];
      if (this.selectedTypes[this.draggedColumn] != 'indicator') {
        this.xTitle = this.selectedTypes[this.draggedColumn];
        if (this.selectedTypes[this.draggedColumn] == 'ratio') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.xValues.push(this.ratios[rowIndex][this.draggedColumn]);
            }
          });
        }
        if (this.selectedTypes[this.draggedColumn] == 'difference') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.xValues.push(this.diffs[rowIndex][this.draggedColumn]);
            }
          });
        }
        if (this.selectedTypes[this.draggedColumn] == 'variation') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.xValues.push(this.variations[rowIndex][this.draggedColumn]);
            }
          });
        }
      } else {
        if (this.rows[0].type == 'classic') {
          if (this.type == 'financial') {
            this.classicFinancialIndicators.map((indicator) => {
              indicator.items.map((item) => {
                if (item.value == this.ind[0][this.draggedColumn]) {
                  this.xTitle = item.label;
                }
              });
            });
          } else {
            this.classicImpactDataIndicators.map((indicator) => {
              if (indicator.value == this.ind[0][this.draggedColumn]) {
                this.xTitle = indicator.label;
              }
            });
          }
        }
        if (this.rows[0].type == 'banking') {
          if (this.type == 'financial') {
            this.bankingFinancialIndicators.map((indicator) => {
              indicator.items.map((item) => {
                if (item.value == this.ind[0][this.draggedColumn]) {
                  this.xTitle = item.label;
                }
              });
            });
          } else {
            this.bankingImpactDataIndicators.map((indicator) => {
              if (indicator.value == this.ind[0][this.draggedColumn]) {
                this.xTitle = indicator.label;
              }
            });
          }
        }
        if (this.rows[0].type == 'insurance') {
          if (this.type == 'financial') {
            this.insuranceFinancialIndicators.map((indicator) => {
              indicator.items.map((item) => {
                if (item.value == this.ind[0][this.draggedColumn]) {
                  this.xTitle = item.label;
                }
              });
            });
          } else {
            this.insuranceImpactDataIndicators.map((indicator) => {
              if (indicator.value == this.ind[0][this.draggedColumn]) {
                this.xTitle = indicator.label;
              }
            });
          }
        }
        this.rows.map((r) => {
          if (r.id != null) {
            let rowIndex: number = this.rows.indexOf(r);
            this.xValues.push(this.values[rowIndex][this.draggedColumn]);
          }
        });
      }
    } else {
      this.yValues = [];
      if (this.selectedTypes[this.draggedColumn] != 'indicator') {
        this.yTitle = this.selectedTypes[this.draggedColumn];
        if (this.selectedTypes[this.draggedColumn] == 'ratio') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.yValues.push(this.ratios[rowIndex][this.draggedColumn]);
            }
          });
        }
        if (this.selectedTypes[this.draggedColumn] == 'difference') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.yValues.push(this.diffs[rowIndex][this.draggedColumn]);
            }
          });
        }
        if (this.selectedTypes[this.draggedColumn] == 'variation') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.yValues.push(this.variations[rowIndex][this.draggedColumn]);
            }
          });
        }
      } else {
        if (this.rows[0].type == 'classic') {
          if (this.type == 'financial') {
            this.classicFinancialIndicators.map((indicator) => {
              indicator.items.map((item) => {
                if (item.value == this.ind[0][this.draggedColumn]) {
                  this.yTitle = item.label;
                }
              });
            });
          } else {
            this.classicImpactDataIndicators.map((indicator) => {
              if (indicator.value == this.ind[0][this.draggedColumn]) {
                this.yTitle = indicator.label;
              }
            });
          }
        }
        if (this.rows[0].type == 'banking') {
          if (this.type == 'financial') {
            this.bankingFinancialIndicators.map((indicator) => {
              indicator.items.map((item) => {
                if (item.value == this.ind[0][this.draggedColumn]) {
                  this.yTitle = item.label;
                }
              });
            });
          } else {
            this.bankingImpactDataIndicators.map((indicator) => {
              if (indicator.value == this.ind[0][this.draggedColumn]) {
                this.yTitle = indicator.label;
              }
            });
          }
        }
        if (this.rows[0].type == 'insurance') {
          if (this.type == 'financial') {
            this.insuranceFinancialIndicators.map((indicator) => {
              indicator.items.map((item) => {
                if (item.value == this.ind[0][this.draggedColumn]) {
                  this.yTitle = item.label;
                }
              });
            });
          } else {
            this.insuranceImpactDataIndicators.map((indicator) => {
              if (indicator.value == this.ind[0][this.draggedColumn]) {
                this.yTitle = indicator.label;
              }
            });
          }
        }
        this.rows.map((r) => {
          if (r.id != null) {
            let rowIndex: number = this.rows.indexOf(r);
            this.yValues.push(this.values[rowIndex][this.draggedColumn]);
          }
        });
      }
    }
    let data: any[] = [];
    for (let i = 0; i < this.xValues.length; i++) {
      if (this.xValues[i] != null && this.yValues != null) {
        let point: any = [this.xValues[i], this.yValues[i]];
        data.push(point);
      }
    }
    this.chartOptions = {
      chart: {
        type: 'scatter',
        zoomType: 'xy',
      },
      title: {
        text: 'Selected indicators values distribution',
      },
      xAxis: {
        title: {
          enabled: true,
          text: this.xTitle,
        },
        startOnTick: true,
        endOnTick: true,
        showLastLabel: true,
      },
      yAxis: {
        title: {
          text: this.yTitle,
        },
      },
      legend: {
        layout: 'vertical',
        align: 'left',
        verticalAlign: 'top',
        x: 100,
        y: 70,
        floating: true,
        borderWidth: 1,
      },
      plotOptions: {
        scatter: {
          marker: {
            radius: 5,
            states: {
              hover: {
                enabled: true,
                lineColor: 'rgb(100,100,100)',
              },
            },
          },
          states: {
            hover: {
              marker: {
                enabled: false,
              },
            },
          },
          tooltip: {
            headerFormat: '<b>{series.name}</b><br>',
            pointFormat: '({point.x} , {point.y})',
          },
        },
      },
      series: [
        {
          name: 'Values',
          color: 'rgba(223, 83, 83, .5)',
          data,
        },
      ],
    };
    if (this.xDropped && this.yDropped) {
      this.showChart = true;
      this.dropBlock = false;
    }
  }

  initializeChartFielset() {
    this.xValues = [];
    this.yValues = [];
    this.xTitle = '';
    this.yTitle = '';
    this.chartOptions = {
      chart: {
        type: 'scatter',
        zoomType: 'xy',
      },
      title: {
        text: '',
      },
      xAxis: {
        title: {
          enabled: true,
          text: '',
        },
        startOnTick: true,
        endOnTick: true,
        showLastLabel: true,
      },
      yAxis: {
        title: {
          text: '',
        },
      },
      legend: {
        layout: 'vertical',
        align: 'left',
        verticalAlign: 'top',
        x: 100,
        y: 70,
        floating: true,
        borderWidth: 1,
      },
      plotOptions: {
        scatter: {
          marker: {
            radius: 5,
            states: {
              hover: {
                enabled: true,
                lineColor: 'rgb(100,100,100)',
              },
            },
          },
          states: {
            hover: {
              marker: {
                enabled: false,
              },
            },
          },
          tooltip: {
            headerFormat: '<b>{series.name}</b><br>',
            pointFormat: '{point.x} cm, {point.y} kg',
          },
        },
      },
      series: [],
    };
    this.showChart = false;
    this.dropBlock = true;
    this.xDropped = false;
    this.yDropped = false;
  }

  deleteColumn(index) {
    this.rows.map((r) => {
      if (r.id == null) {
        this.ind[0].splice(index, 1);
        this.yrs[0].splice(index, 1);
        this.reps[0].splice(index, 1);
      } else {
        let rowIndex: number = this.rows.indexOf(r);
        this.ind[rowIndex].splice(index, 1);
        this.values[rowIndex].splice(index, 1);
        if (this.ratios[rowIndex] != undefined) {
          this.ratios[rowIndex].splice(index, 1);
        }
        if (this.diffs[rowIndex] != undefined) {
          this.diffs[rowIndex].splice(index, 1);
        }
        if (this.variations[rowIndex] != undefined) {
          this.variations[rowIndex].splice(index, 1);
        }
        if (this.fValues[rowIndex] != undefined) {
          this.fValues[rowIndex].splice(index, 1);
        }
        if (this.sValues[rowIndex] != undefined) {
          this.sValues[rowIndex].splice(index, 1);
        }
        if (this.firstDraggedLabels[rowIndex] != undefined) {
          this.firstDraggedLabels.splice(index, 1);
        }
        if (this.secondDraggedLabels[rowIndex] != undefined) {
          this.secondDraggedLabels.splice(index, 1);
        }
      }
    });
    this.cols.splice(index, 1);
    this.selectedTypes.splice(index, 1);
  }

  dropChartAxe(event) {
    if (event.target.id == 'chartX') {
      this.xValues = [];
      if (this.selectedTypes[this.draggedColumn] != 'indicator') {
        this.xTitle = this.selectedTypes[this.draggedColumn];
        if (this.selectedTypes[this.draggedColumn] == 'ratio') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.xValues.push(this.ratios[rowIndex][this.draggedColumn]);
            }
          });
        }
        if (this.selectedTypes[this.draggedColumn] == 'difference') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.xValues.push(this.diffs[rowIndex][this.draggedColumn]);
            }
          });
        }
        if (this.selectedTypes[this.draggedColumn] == 'variation') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.xValues.push(this.variations[rowIndex][this.draggedColumn]);
            }
          });
        }
      } else {
        if (this.rows[0].type == 'classic') {
          if (this.type == 'financial') {
            this.classicFinancialIndicators.map((indicator) => {
              indicator.items.map((item) => {
                if (item.value == this.ind[0][this.draggedColumn]) {
                  this.xTitle = item.label;
                }
              });
            });
          } else {
            this.classicImpactDataIndicators.map((indicator) => {
              if (indicator.value == this.ind[0][this.draggedColumn]) {
                this.xTitle = indicator.label;
              }
            });
          }
        }
        if (this.rows[0].type == 'banking') {
          if (this.type == 'financial') {
            this.bankingFinancialIndicators.map((indicator) => {
              indicator.items.map((item) => {
                if (item.value == this.ind[0][this.draggedColumn]) {
                  this.xTitle = item.label;
                }
              });
            });
          } else {
            this.bankingImpactDataIndicators.map((indicator) => {
              if (indicator.value == this.ind[0][this.draggedColumn]) {
                this.xTitle = indicator.label;
              }
            });
          }
        }
        if (this.rows[0].type == 'insurance') {
          if (this.type == 'financial') {
            this.insuranceFinancialIndicators.map((indicator) => {
              indicator.items.map((item) => {
                if (item.value == this.ind[0][this.draggedColumn]) {
                  this.xTitle = item.label;
                }
              });
            });
          } else {
            this.insuranceImpactDataIndicators.map((indicator) => {
              if (indicator.value == this.ind[0][this.draggedColumn]) {
                this.xTitle = indicator.label;
              }
            });
          }
        }
        this.rows.map((r) => {
          if (r.id != null) {
            let rowIndex: number = this.rows.indexOf(r);
            this.xValues.push(this.values[rowIndex][this.draggedColumn]);
          }
        });
      }
    } else {
      this.yValues = [];
      if (this.selectedTypes[this.draggedColumn] != 'indicator') {
        this.yTitle = this.selectedTypes[this.draggedColumn];
        if (this.selectedTypes[this.draggedColumn] == 'ratio') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.yValues.push(this.ratios[rowIndex][this.draggedColumn]);
            }
          });
        }
        if (this.selectedTypes[this.draggedColumn] == 'difference') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.yValues.push(this.diffs[rowIndex][this.draggedColumn]);
            }
          });
        }
        if (this.selectedTypes[this.draggedColumn] == 'variation') {
          this.rows.map((r) => {
            if (r.id != null) {
              let rowIndex: number = this.rows.indexOf(r);
              this.yValues.push(this.variations[rowIndex][this.draggedColumn]);
            }
          });
        }
      } else {
        if (this.rows[0].type == 'classic') {
          if (this.type == 'financial') {
            this.classicFinancialIndicators.map((indicator) => {
              indicator.items.map((item) => {
                if (item.value == this.ind[0][this.draggedColumn]) {
                  this.yTitle = item.label;
                }
              });
            });
          } else {
            this.classicImpactDataIndicators.map((indicator) => {
              if (indicator.value == this.ind[0][this.draggedColumn]) {
                this.yTitle = indicator.label;
              }
            });
          }
        }
        if (this.rows[0].type == 'banking') {
          if (this.type == 'financial') {
            this.bankingFinancialIndicators.map((indicator) => {
              indicator.items.map((item) => {
                if (item.value == this.ind[0][this.draggedColumn]) {
                  this.yTitle = item.label;
                }
              });
            });
          } else {
            this.bankingImpactDataIndicators.map((indicator) => {
              if (indicator.value == this.ind[0][this.draggedColumn]) {
                this.yTitle = indicator.label;
              }
            });
          }
        }
        if (this.rows[0].type == 'insurance') {
          if (this.type == 'financial') {
            this.insuranceFinancialIndicators.map((indicator) => {
              indicator.items.map((item) => {
                if (item.value == this.ind[0][this.draggedColumn]) {
                  this.yTitle = item.label;
                }
              });
            });
          } else {
            this.insuranceImpactDataIndicators.map((indicator) => {
              if (indicator.value == this.ind[0][this.draggedColumn]) {
                this.yTitle = indicator.label;
              }
            });
          }
        }
        this.rows.map((r) => {
          if (r.id != null) {
            let rowIndex: number = this.rows.indexOf(r);
            this.yValues.push(this.values[rowIndex][this.draggedColumn]);
          }
        });
      }
    }
    let data: any[] = [];
    for (let i = 0; i < this.xValues.length; i++) {
      if (this.xValues[i] != null && this.yValues != null) {
        let point: any = [this.xValues[i], this.yValues[i]];
        data.push(point);
      }
    }
    this.chartOptions = {
      chart: {
        type: 'scatter',
        zoomType: 'xy',
      },
      title: {
        text: 'Selected indicators values distribution',
      },
      xAxis: {
        title: {
          enabled: true,
          text: this.xTitle,
        },
        startOnTick: true,
        endOnTick: true,
        showLastLabel: true,
      },
      yAxis: {
        title: {
          text: this.yTitle,
        },
      },
      legend: {
        layout: 'vertical',
        align: 'left',
        verticalAlign: 'top',
        x: 100,
        y: 70,
        floating: true,
        borderWidth: 1,
      },
      plotOptions: {
        scatter: {
          marker: {
            radius: 5,
            states: {
              hover: {
                enabled: true,
                lineColor: 'rgb(100,100,100)',
              },
            },
          },
          states: {
            hover: {
              marker: {
                enabled: false,
              },
            },
          },
          tooltip: {
            headerFormat: '<b>{series.name}</b><br>',
            pointFormat: '({point.x} , {point.y})',
          },
        },
      },
      series: [
        {
          name: 'Values',
          color: 'rgba(223, 83, 83, .5)',
          data,
        },
      ],
    };
    this.showChart = true;
  }

  saveConfiguration() {
    let config: ComparatorConfiguration = new ComparatorConfiguration();
    config.id = !isNil(this.config) ? this.config : null;
    config.name = this.configName;
    if (this.checkedCompanies.length != 0) {
      this.checkedCompanies.map((checkedCompany) => {
        this.dbCompanies.map((company) => {
          if (company.id == checkedCompany.value) {
            config.companies.push(company);
          }
        });
      });
    }
    if (this.rows.length > 1) {
      this.rows.map((row) => {
        if (row.id != null) {
          this.dbCompanies.map((company) => {
            if (company.id == +row.id) {
              config.filteredCompanies.push(company);
            }
          });
        }
      });
    }
    if (this.selectedFunds.length != 0) {
      this.selectedFunds.map((checkedFund) => {
        this.dbFunds.map((fund) => {
          if (fund.id == +checkedFund.value) {
            config.funds.push(fund);
          }
        });
      });
    }
    this.dbFinancialSectors.map((financialSector) => {
      if (financialSector.value.toLowerCase() == this.selectedFinancialSectors.value.toLowerCase()) {
        config.financialSectors.push(financialSector);
      }
    });

    if (this.selectedCountries.length != 0) {
      this.selectedCountries.map((country) => {
        let id: number = this.getCountryId(country.label);
        config.countries.push(id);
      });
    }
    if (this.selectedSectors.length != 0) {
      this.selectedSectors.map((sector) => {
        let id: number = this.getSectorId(sector);
        config.sectorsGICS.push(id);
      });
    }
    this.cols.map((column) => {
      let index: number = this.cols.indexOf(column);
      if (index != 0) {
        let bloc: PortalComparatorBloc = new PortalComparatorBloc();
        if (this.selectedTypes[index] == 'indicator') {
          let indicatorBloc: IndicatorBloc = new IndicatorBloc();
          indicatorBloc.indicator = this.ind[0][index];
          indicatorBloc.year = this.yrs[0][index];
          if (this.type == 'financial') {
            indicatorBloc.quarter = this.reps[0][index];
          }
          bloc.indicatorBloc = indicatorBloc;
          config.financialComparisonParameters.push(bloc);
        } else {
          let operationBloc: OperationBloc = new OperationBloc();
          operationBloc.operation = this.selectedTypes[index];
          if (this.type == 'financial') {
            config.type = 'Financial';
            // let flabel: string = document.getElementById('0fVal' + index).innerText;
            if (this.firstDraggedLabels[index] != undefined) {
              let flabel: string = this.firstDraggedLabels[index];
              let ffirstOcc: number = flabel.split('-', 1).join('-').length;
              let fsecondOcc: number = flabel.split('-', 2).join('-').length;
              let find = flabel.substring(0, ffirstOcc);
              let fyear = flabel.substring(ffirstOcc + 1, fsecondOcc);
              let freport = flabel.substring(fsecondOcc + 1, flabel.length);
              let firstIndBloc: IndicatorBloc = new IndicatorBloc();
              firstIndBloc.indicator = find;
              firstIndBloc.year = fyear;
              firstIndBloc.quarter = freport;
              operationBloc.firstBloc = firstIndBloc;
            }

            // let slabel: string = document.getElementById('0sVal' + index).innerText;
            if (this.secondDraggedLabels[index] != undefined) {
              let slabel: string = this.secondDraggedLabels[index];
              let sfirstOcc: number = slabel.split('-', 1).join('-').length;
              let ssecondOcc: number = slabel.split('-', 2).join('-').length;
              let sind = slabel.substring(0, sfirstOcc);
              let syear = slabel.substring(sfirstOcc + 1, ssecondOcc);
              let sreport = slabel.substring(ssecondOcc + 1, slabel.length);
              let secondIndBloc: IndicatorBloc = new IndicatorBloc();
              secondIndBloc.indicator = sind;
              secondIndBloc.year = syear;
              secondIndBloc.quarter = sreport;
              operationBloc.secondBloc = secondIndBloc;
            }
          } else {
            config.type = 'ImpactData';
            if (this.firstDraggedLabels[index] != undefined) {
              let flabel: string = this.firstDraggedLabels[index];
              let ffirstOcc: number = flabel.split('-', 1).join('-').length;
              let find = flabel.substring(0, ffirstOcc);
              let fyear = flabel.substring(ffirstOcc + 1, flabel.length);
              let firstIndBloc: IndicatorBloc = new IndicatorBloc();
              firstIndBloc.indicator = find;
              firstIndBloc.year = fyear;
              operationBloc.firstBloc = firstIndBloc;
            }
            if (this.secondDraggedLabels[index] != undefined) {
              let slabel: string = this.secondDraggedLabels[index];
              let sfirstOcc: number = slabel.split('-', 1).join('-').length;
              let sind = slabel.substring(0, sfirstOcc);
              let syear = slabel.substring(sfirstOcc + 1, slabel.length);
              let secondIndBloc: IndicatorBloc = new IndicatorBloc();
              secondIndBloc.indicator = sind;
              secondIndBloc.year = syear;
              operationBloc.secondBloc = secondIndBloc;
            }
          }
          bloc.indicatorBloc = null;
          bloc.operationBloc = operationBloc;
          config.financialComparisonParameters.push(bloc);
        }
      }
    });
    if (this.xValues.length != 0 && this.yValues.length != 0) {
      config.xTitle = this.xTitle;
      config.yTitle = this.yTitle;
      config.xValues = [...this.xValues];
      config.yValues = [...this.yValues];
    }
    console.log(config);
    this.comparatorService.saveComparatorConfiguration(config).subscribe((res) => {});
    this.displayConfig = false;
    this.configName = '';
  }

  loadConfiguration(confId) {
    this.comparatorService.getFinancialComparatorConfigurationById(confId).subscribe((res) => {
      if (res['companies'].length != 0) {
        this.checkedCompanies = [];
        res['companies'].map((company) => {
          company.label = company.name;
          company.value = company.id;
          this.checkedCompanies.push(company);
        });
      }
      this.selectedFinancialSectors = { label: '', value: '' };
      this.selectedFinancialSectors.label = res['financialSectors'][0].value;
      this.selectedFinancialSectors.value = res['financialSectors'][0].value;
      // if (res['financialSectors'].length != 0) {
      //   this.checkedFinancialSectors = [];
      //   res['financialSectors'].map(financialSector => {
      //     this.checkedFinancialSectors.push(financialSector.value);
      //   })
      // }
      if (res['funds'].length != 0) {
        this.checkedFunds = [];
        res['funds'].map((fund) => {
          fund.label = fund.name;
          this.selectedFunds.push(fund);
        });
      }
      if (res['sectorsGICS'].length != 0) {
        res['sectorsGICS'].map((sectId) => {
          let GICS: any = this.getSectorNode(sectId);
          let node: TreeNode = { label: '' };
          node.label = GICS.name;
          this.sectorComponent.change(true, node);
          this.sectorComponent.selectNode(GICS.name, this.sectorComponent.countryDatas);
        });
      }
      if (res['countries'].length != 0) {
        res['countries'].map((countryId) => {
          let country: any = this.getCountryById(countryId);
          let node: TreeNode = { label: '' };
          node.label = country.name;
          this.countryComponent.change(true, node);
          this.countryComponent.selectNode(country.name, this.countryComponent.countryDatas);
        });
      }
      if (res['xTitle'] != null && res['yTitle'] != null) {
        if (res['xTitle'].lenght != 0 && res['yTitle'].lenght != 0) {
          let data: any[] = [];
          this.xValues = res['xValues'];
          this.yValues = res['yValues'];
          this.xTitle = res['xTitle'];
          this.yTitle = res['yTitle'];
          for (let i = 0; i < this.xValues.length; i++) {
            let point: any = [this.xValues[i], this.yValues[i]];
            data.push(point);
          }
          this.chartOptions = {
            chart: {
              type: 'scatter',
              zoomType: 'xy',
            },
            title: {
              text: 'Selected indicators values distribution',
            },
            xAxis: {
              title: {
                enabled: true,
                text: this.xTitle,
              },
              startOnTick: true,
              endOnTick: true,
              showLastLabel: true,
            },
            yAxis: {
              title: {
                text: this.yTitle,
              },
            },
            legend: {
              layout: 'vertical',
              align: 'left',
              verticalAlign: 'top',
              x: 100,
              y: 70,
              floating: true,
              borderWidth: 1,
            },
            plotOptions: {
              scatter: {
                marker: {
                  radius: 5,
                  states: {
                    hover: {
                      enabled: true,
                      lineColor: 'rgb(100,100,100)',
                    },
                  },
                },
                states: {
                  hover: {
                    marker: {
                      enabled: false,
                    },
                  },
                },
                tooltip: {
                  headerFormat: '<b>{series.name}</b><br>',
                  pointFormat: '({point.x} , {point.y})',
                },
              },
            },
            series: [
              {
                name: 'Values',
                color: 'rgba(223, 83, 83, .5)',
                data,
              },
            ],
          };
          this.showChart = true;
          this.dropBlock = false;
        }
      }

      if (res['financialComparisonParameters'].length != 0) {
        this.generateComparisonTable(res['financialComparisonParameters'], res['filteredCompanies']);
      }
    });
  }

  generateComparisonTable(comparisonParameters: PortalComparatorBloc[], companies) {
    this.cols = [{ header: 'Company', field: '' }];
    let row: any = { value: '', type: '', id: null };
    row.type = this.selectedFinancialSectors.value.toLowerCase();
    this.rows.push(row);
    companies.map((comp) => {
      let row: any = { value: '', type: '', id: '' };
      row.id = comp.id;
      row.value = comp.name;
      !isNil(comp.sector) ? comp.sector.toLowerCase() : null;
      this.rows.push(row);
    });
    for (let i = 0; i < this.rows.length; i += 1) {
      this.ind[i] = [];
      this.yrs[i] = [];
      this.reps[i] = [];
      this.values[i] = [];
      this.fValues[i] = [];
      this.sValues[i] = [];
      this.ratios[i] = [];
      this.diffs[i] = [];
      this.variations[i] = [];
    }
    comparisonParameters.map((bloc) => {
      let column: any = { header: null, field: '' };
      this.cols.push(column);
      let index: number = comparisonParameters.indexOf(bloc);
      if (bloc.indicatorBloc != null) {
        this.selectedTypes[index + 1] = 'indicator';
        this.ind[0][index + 1] = bloc.indicatorBloc.indicator;
        this.yrs[0][index + 1] = bloc.indicatorBloc.year;
        if (this.type == 'financial') {
          this.reps[0][index + 1] = bloc.indicatorBloc.quarter;
        }
        if (this.type == 'financial') {
          this.onFinancialOptionChanged(0, index + 1, 'indicator');
        } else {
          this.onImpactDataOptionChanged(0, index + 1, 'indicator');
        }
      }
      if (bloc.operationBloc != null) {
        this.selectedTypes[index + 1] = bloc.operationBloc.operation;
        this.cd.detectChanges();
        this.setHtmlElement(index + 1, bloc.operationBloc);
      }
    });
  }

  setHtmlElement(index: number, operationBloc: OperationBloc) {
    var firstDrops = document.getElementsByName('firstDrop');
    var secodDrops = document.getElementsByName('secondDrop');
    if (this.type == 'financial') {
      firstDrops[
        firstDrops.length - 1
      ].innerHTML = `${operationBloc.firstBloc.indicator}-${operationBloc.firstBloc.year}-${operationBloc.firstBloc.quarter}`;
      secodDrops[
        secodDrops.length - 1
      ].innerHTML = `${operationBloc.secondBloc.indicator}-${operationBloc.secondBloc.year}-${operationBloc.secondBloc.quarter}`;
      this.firstDraggedLabels[
        index
      ] = `${operationBloc.firstBloc.indicator}-${operationBloc.firstBloc.year}-${operationBloc.firstBloc.quarter}`;
      this.secondDraggedLabels[
        index
      ] = `${operationBloc.secondBloc.indicator}-${operationBloc.secondBloc.year}-${operationBloc.secondBloc.quarter}`;
    } else {
      firstDrops[
        firstDrops.length - 1
      ].innerHTML = `${operationBloc.firstBloc.indicator}-${operationBloc.firstBloc.year}`;
      secodDrops[
        secodDrops.length - 1
      ].innerHTML = `${operationBloc.secondBloc.indicator}-${operationBloc.secondBloc.year}`;
      this.firstDraggedLabels[index] = `${operationBloc.firstBloc.indicator}-${operationBloc.firstBloc.year}`;
      this.secondDraggedLabels[index] = `${operationBloc.secondBloc.indicator}-${operationBloc.secondBloc.year}`;
    }

    this.rows.map(async (r) => {
      if (r.id != null) {
        let rowIndex: number = this.rows.indexOf(r);
        if (this.fValues[rowIndex] == undefined) {
          this.fValues[rowIndex] = [];
        }
        let y1: number = Number(operationBloc.firstBloc.year.match(/\d+$/));
        let y2: number = Number(operationBloc.secondBloc.year.match(/\d+$/));
        if (this.type == 'financial') {
          if (this.rows[0].type == 'classic') {
            await this.comparatorService
              .getComparatorClassicFinancial(this.rows[rowIndex].id, y1, operationBloc.firstBloc.quarter)
              .toPromise()
              .then((res) => {
                if (res != null) {
                  this.fValues[rowIndex][index] = res[operationBloc.firstBloc.indicator];
                } else {
                  this.fValues[rowIndex][index] = null;
                }
              });
            await this.comparatorService
              .getComparatorClassicFinancial(this.rows[rowIndex].id, y2, operationBloc.secondBloc.quarter)
              .toPromise()
              .then((res) => {
                if (res != null) {
                  this.sValues[rowIndex][index] = res[operationBloc.secondBloc.indicator];
                } else {
                  this.sValues[rowIndex][index] = null;
                }
              });
          } else if (this.rows[0].type == 'banking') {
            await this.comparatorService
              .getComparatorBankingFinancial(this.rows[rowIndex].id, y1, operationBloc.firstBloc.quarter)
              .toPromise()
              .then((res) => {
                if (res != null) {
                  this.fValues[rowIndex][index] = res[operationBloc.firstBloc.indicator];
                } else {
                  this.fValues[rowIndex][index] = null;
                }
              });
            await this.comparatorService
              .getComparatorBankingFinancial(this.rows[rowIndex].id, y2, operationBloc.secondBloc.quarter)
              .toPromise()
              .then((res) => {
                if (res != null) {
                  this.sValues[rowIndex][index] = res[operationBloc.secondBloc.indicator];
                } else {
                  this.sValues[rowIndex][index] = null;
                }
              });
          } else if (this.rows[0].type == 'insurance') {
            await this.comparatorService
              .getComparatorInsuranceFinancial(this.rows[rowIndex].id, y1, operationBloc.firstBloc.quarter)
              .toPromise()
              .then((res) => {
                if (res != null) {
                  this.fValues[rowIndex][index] = res[operationBloc.firstBloc.indicator];
                } else {
                  this.fValues[rowIndex][index] = null;
                }
              });
            await this.comparatorService
              .getComparatorInsuranceFinancial(this.rows[rowIndex].id, y2, operationBloc.secondBloc.quarter)
              .toPromise()
              .then((res) => {
                if (res != null) {
                  this.sValues[rowIndex][index] = res[operationBloc.firstBloc.indicator];
                } else {
                  this.sValues[rowIndex][index] = null;
                }
              });
          }
        } else {
          //add Impact data implementation
          if (this.rows[0].type == 'classic') {
            await this.comparatorService
              .getComparatorClassicImpact(this.rows[rowIndex].id, y1)
              .toPromise()
              .then((res) => {
                if (res != null) {
                  this.fValues[rowIndex][index] = res[operationBloc.firstBloc.indicator];
                } else {
                  this.fValues[rowIndex][index] = null;
                }
              });
            await this.comparatorService
              .getComparatorClassicImpact(this.rows[rowIndex].id, y2)
              .toPromise()
              .then((res) => {
                if (res != null) {
                  this.sValues[rowIndex][index] = res[operationBloc.secondBloc.indicator];
                } else {
                  this.sValues[rowIndex][index] = null;
                }
              });
          } else if (this.rows[0].type == 'banking') {
            await this.comparatorService
              .getComparatorBankingImpact(this.rows[rowIndex].id, y1)
              .toPromise()
              .then((res) => {
                if (res != null) {
                  this.fValues[rowIndex][index] = res[operationBloc.firstBloc.indicator];
                } else {
                  this.fValues[rowIndex][index] = null;
                }
              });
            await this.comparatorService
              .getComparatorBankingImpact(this.rows[rowIndex].id, y2)
              .toPromise()
              .then((res) => {
                if (res != null) {
                  this.sValues[rowIndex][index] = res[operationBloc.secondBloc.indicator];
                } else {
                  this.sValues[rowIndex][index] = null;
                }
              });
          } else if (this.rows[0].type == 'insurance') {
            await this.comparatorService
              .getComparatorInsuranceImpact(this.rows[rowIndex].id, y1)
              .toPromise()
              .then((res) => {
                if (res != null) {
                  this.fValues[rowIndex][index] = res[operationBloc.firstBloc.indicator];
                } else {
                  this.fValues[rowIndex][index] = null;
                }
              });
            await this.comparatorService
              .getComparatorInsuranceImpact(this.rows[rowIndex].id, y2)
              .toPromise()
              .then((res) => {
                if (res != null) {
                  this.sValues[rowIndex][index] = res[operationBloc.firstBloc.indicator];
                } else {
                  this.sValues[rowIndex][index] = null;
                }
              });
          }
        }
        this.calculateColumnOperationValues(index);
      }
    });
  }

  calculateColumnOperationValues(index) {
    this.rows.map((row) => {
      if (row.id != null) {
        let rowIndex: number = this.rows.indexOf(row);
        if (this.fValues[rowIndex] != undefined && this.sValues[rowIndex] != undefined) {
          if (this.fValues[rowIndex][index] != null && this.sValues[rowIndex][index] != null) {
            if (this.selectedTypes[index] == 'ratio') {
              this.ratios[rowIndex][index] = this.sValues[rowIndex][index] / this.fValues[rowIndex][index];
            }
            if (this.selectedTypes[index] == 'difference') {
              this.diffs[rowIndex][index] = this.sValues[rowIndex][index] - this.fValues[rowIndex][index];
            }
            if (this.selectedTypes[index] == 'variation') {
              this.variations[rowIndex][index] =
                ((this.sValues[rowIndex][index] - this.fValues[rowIndex][index]) / this.fValues[rowIndex][index]) * 100;
            }
          } else {
            if (this.selectedTypes[index] == 'ratio') {
              this.ratios[rowIndex][index] = null;
            }
            if (this.selectedTypes[index] == 'difference') {
              this.diffs[rowIndex][index] = null;
            }
            if (this.selectedTypes[index] == 'variation') {
              this.variations[rowIndex][index] = null;
            }
          }
        }
      }
    });
  }

  displayConfigDialog() {
    this.displayConfig = true;
  }

  validFilter() {
    return !isNil(this.selectedFinancialSectors);
  }
}
