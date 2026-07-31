export class ComparatorConstants {
  public static get YEARS(): any[] {
    let years: any[] = [];
    for (let i = 2030; i > 1969; i--) {
      let year: any = { label: '', value: '' };
      year.label = i.toString();
      year.value = i.toString();
      years.push(year);
    }
    return years;
  }

  public static get CLASSICFINANCIALINDICATORS(): any[] {
    return [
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
          { label: 'Total shareholders funds', value: 'totalShareholdersFunds' },
          { label: 'Reserves', value: 'reserves' },
          { label: 'Net income of the period', value: 'netIncomeOfThePeriod' },
          { label: 'Non controlling interests', value: 'nonControllingInterests' },
        ],
      },
      {
        label: 'Liabilities',
        items: [
          { label: 'Long term loans', value: 'longTermLoans' },
          { label: 'Suppliers', value: 'suppliers' },
          { label: 'Other current liabilities', value: 'otherCurrentLiabilities' },
          { label: 'Overdraft and short term loans', value: 'overdraftAndShortTermLoans' },
          { label: 'Total shareholders funds liabilities', value: 'totalShareholdersFundsLiabilities' },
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
          { label: 'Other operation expenses', value: 'otherOperationExpenses' },
          { label: 'Depreciation and amortization cost', value: 'depreciationAndAmortizationCost' },
          { label: 'Financial costs', value: 'financialCosts' },
          { label: 'Ordinary losses', value: 'ordinaryLosses' },
          { label: 'Profit before taxes', value: 'profitBeforeTaxes' },
          { label: 'Profit of the year', value: 'profitOfTheYear' },
          { label: 'Profit of the year after interests', value: 'profitOfTheYearAfterInterests' },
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
  }
  public static get BANKINGFINANCIALINDICATORS(): any[] {
    return [
      {
        label: 'BS Indicators',
        items: [
          { label: 'Total assets', value: 'totalAssets' },
          { label: 'Gross loan portfolio', value: 'grossLoanPortfolio' },
          { label: 'Loss loan reserve', value: 'lossLoanReserve' },
          { label: 'International loans and lines', value: 'internationalLoansAndLines' },
          { label: 'Individual deposits and savings', value: 'individualDepositsAndSavings' },
          { label: 'Net equity', value: 'netEquity' },
          { label: 'Par 30 or non performing loans', value: 'parOrNonPerformingLoans' },
          { label: 'Net loan portfolio', value: 'netLoanPortfolio' },
          { label: 'Local institutional deposits,savings and loans', value: 'localInstitutionalDeposits' },
          { label: 'Off balance sheet guarantees', value: 'offBalanceSheetGuarantees' },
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
          { label: 'Cost of risk/net banking income', value: 'costOfRiskOrNetBankingIncome' },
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
          { label: 'Number of outstanding loans', value: 'averageOfOutstandingLoans' },
          { label: 'Number of employees', value: 'averageOfEmployees' },
          { label: 'Number of cost of funding', value: 'averageCostOfFunding' },
          {
            label: 'Number of individual deposit and savings Accounts',
            value: 'averageOfIndividualDepositAndSavingsAccounts',
          },
          { label: 'Number of branches and outlets', value: 'averageOfBranchesAndOutlets' },
        ],
      },
      {
        label: 'Technical assistance and grants',
        items: [
          { label: 'Grants received through holding', value: 'grantsReceivedThroughHolding' },
          { label: 'Grants received directly by company', value: 'grantsReceivedDirectlyByCompany' },
          { label: 'Total cost of technical assistance', value: 'totalCostOfTechnicalAssistance' },
          { label: 'Technical assistance coverage by grants', value: 'technicalAssistanceCoverageByGrants' },
        ],
      },
    ];
  }
  public static get INSURANCEFINANCIALINDICATORS(): any[] {
    return [
      {
        label: 'P&L Indicators',
        items: [
          { label: 'Gross premiums', value: 'grossPremiums' },
          { label: 'Claims', value: 'claims' },
          { label: 'Increase in provisions for claims', value: 'increaseInProvisionsForClaims' },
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
          { label: 'Underwriting liabilities', value: 'underwritingLiabilities' },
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
          { label: 'Ratios distribution fees', value: 'ratiosDistributionFees' },
          { label: 'Combined ratio', value: 'combinedRatio' },
          { label: 'Share of reinsurers', value: 'shareOfReinsurers' },
        ],
      },
      {
        label: 'Predential indicators',
        items: [
          { label: 'Solvency margin', value: 'solvencyMargin' },
          { label: 'Underwriting liabilities coverage', value: 'underwritingLiabilitiesCoverage' },
        ],
      },
    ];
  }
  public static get CLASSICIMPACTINDICATORS(): any[] {
    return [
      { label: 'Amount invested in training', value: 'amountInvestedInTraining' },
      { label: 'Amount of wages paid', value: 'amountOfWagesPaid' },
      { label: 'Average annual salary', value: 'averageAnnualSalary' },
      { label: 'Exports', value: 'exports' },
      { label: 'Imports', value: 'imports' },
      { label: 'Number of employees received training', value: 'numberOfEmployeesReceivedTraining' },
      { label: 'Number of direct jobs', value: 'numberOfDirectJobs' },
      { label: 'Number of permanent jobs', value: 'numberOfPermanentJobs' },
      { label: 'Number of part time seasonal jobs', value: 'numberOfPartTimeSeasonalJobs' },
      { label: 'Number of women employed', value: 'numberOfWomenEmployed' },
      { label: 'Number of management jobs', value: 'numberOfManagementJobs' },
      { label: 'Number of women holding managerial positions', value: 'numberWomenHoldingManagerialPositions' },
      { label: 'Number of women board company', value: 'numberOfWomenBoardCompany' },
      { label: 'Number of employees aged greater than fifty', value: 'numberEmployeesAgedGTFifty' },
      { label: 'Number of employees aged less than thirty', value: 'numberEmployeesAgedLTThirty' },
      { label: 'Number of dismissals', value: 'numberOfDismissals' },
      { label: 'Taxes and other payments government', value: 'taxesAndOtherPaymentsGovernment' },
      { label: 'Corporate taxes', value: 'corporateTaxes' },
    ];
  }
  public static get BANKINGIMPACTINDICATORS(): any[] {
    return [
      { label: 'Agricultural activities', value: 'agriculturalActivities' },
      { label: 'Consumption', value: 'consumption' },
      { label: 'full time wages', value: 'fullTimeWages' },
      { label: 'full time wages female', value: 'fullTimeWagesFemale' },
      { label: 'Industry and manufacturing', value: 'industryAndManufacturing' },
      { label: 'Income taxes', value: 'incomeTaxes' },
      { label: 'Infrastructure', value: 'infrastructure' },
      { label: 'Loans disbursed during year', value: 'loansDisbursedDuringYear' },
      { label: 'Loan portfolio women', value: 'loanPortfolioWomen' },
      { label: 'Loan portfolio men', value: 'loanPortfolioMen' },
      { label: 'List of certifications and endorsements', value: 'listOfCertificationsAndEndorsements' },
      { label: 'List of memberships and partnerships', value: 'listOfMembershipsAndPartnerships' },
      { label: 'Net loan portfolio', value: 'netLoanportfolio' },
      { label: 'Number of branches', value: 'numberOfBranches' },
      { label: 'Number of branches outside capital city', value: 'numberOfBranchesOutsideCapitalCity' },
      { label: 'Number of full time employees', value: 'numberOfFullTimeEmployees' },
      { label: 'Number of temporary employees', value: 'numberOfTemporaryEmployees' },
      { label: 'Number of full time female employees', value: 'numberOfFullTimeFemaleEmployees' },
      { label: 'Number of temporary female employees', value: 'numberOfTemporaryFemaleEmployees' },
      { label: 'Number of jobs created during year', value: 'numberOfJobsCeatedDuringYear' },
      { label: 'Number of employees trained', value: 'numberOfEmployeesTrained' },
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
      { label: 'Total housing loan portfolio', value: 'totalHousingLoanPortfolio' },
      { label: 'Total consumer loan portfolio', value: 'totalConsumerLoanPortfolio' },
      { label: 'Total micro entreprises loan portfolio', value: 'totalMicroentreprisesLoanPortfolio' },
      { label: 'Total small entreprises loan portfolio', value: 'totalSmallEntreprisesLoanPortfolio' },
      { label: 'Total medium entreprises loan portfolio', value: 'totalMediumEntreprisesLoanPortfolio' },
      { label: 'Total Corporate Loan Portfolio', value: 'totalCorporateLoanPortfolio' },
      { label: 'Total loan portfolio governments', value: 'totalLoanPortfolioGovernments' },
      { label: 'Total loan portfolio financial insitutions', value: 'totalLoanPortfolioFinancialInsitutions' },
      { label: 'Training expense', value: 'trainingExpense' },
      { label: 'Urban', value: 'urban' },
    ];
  }
  public static get INSURANCEIMPACTINDICATORS(): any[] {
    return [
      { label: 'Breakdown public', value: 'breakdownPublic' },
      { label: 'Breakdown banks', value: 'breakdownBanks' },
      { label: 'Breakdown insurance', value: 'breakdownInsurance' },
      { label: 'Breakdown communication', value: 'breakdownCommunication' },
      { label: 'Breakdown real estate', value: 'breakdownRealEstate' },
      { label: 'Breakdown other placements', value: 'breakdownOtherPlacements' },
      { label: 'Claims paid life individuals', value: 'claimsPaidLifeIndividuals' },
      { label: 'Claims paid life collective', value: 'claimsPaidLifeCollective' },
      { label: 'Claims paid non life individuals', value: 'claimsPaidNonLifeIndividuals' },
      { label: 'Claims paid non life corporates', value: 'claimsPaidNonLifeCorporates' },
      { label: 'Full time wages', value: 'fullTimeWages' },
      { label: 'Full time wages for female', value: 'fullTimeWagesForFemale' },
      { label: 'Gross premiums life individuals', value: 'grossPremiumsLifeIndividuals' },
      { label: 'Gross premiums life corporates', value: 'grossPremiumsLifeCorporates' },
      { label: 'Gross premiums non life individuals', value: 'grossPremiumsNonLifeIndividuals' },
      { label: 'Gross premiums non life corporates', value: 'grossPremiumsNonLifeCorporates' },
      { label: 'Gross premiums women', value: 'grossPremiumsWomen' },
      { label: 'Gross premiums men', value: 'grossPremiumsMen' },
      { label: 'Gross premiums rural', value: 'grossPremiumsRural' },
      { label: 'Gross premiums urban', value: 'grossPremiumsUrban' },
      { label: 'Income taxes', value: 'incomeTaxes' },
      { label: 'Number of inhouse branches', value: 'numberOfInhouseBranches' },
      { label: 'Number of branches of brokers', value: 'numberOfBranchesOfBrokers' },
      { label: 'Number of branches outside capital city', value: 'numberOfBranchesOutsideCapitalCity' },
      { label: 'Number of full time employees', value: 'numberOfFullTimeEmployees' },
      { label: 'Number of temporary employees', value: 'numberOfTemporaryEmployees' },
      { label: 'Number of full time female employees', value: 'numberOfFullTimeFemaleEmployees' },
      { label: 'Number of temporary female employees', value: 'numberOfTemporaryFemaleEmployees' },
      { label: 'Number of jobs created during year', value: 'numberOfJobsCreatedDuringYear' },
      { label: 'Number of departures', value: 'numberOfDepartures' },
      { label: 'Number of employees trained', value: 'numberOfEmployeesTrained' },
      { label: 'Other taxes paid locally', value: 'otherTaxesPaidLocally' },
      { label: 'Percentage', value: 'percentage' },
      { label: 'Percentage of claims reimbursed', value: 'percentageOfClaimsReimbursed' },
      { label: 'Total salaries paid', value: 'totalSalariesPaid' },
      { label: 'Training expense', value: 'trainingExpense' },
      { label: 'Total gross premiums', value: 'totalGrossPremiums' },
    ];
  }
}
