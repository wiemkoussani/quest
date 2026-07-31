app.service('Indicators',['$rootScope',function($rootScope){
	return {
		getIndicators : function(){
			return [
				{
					'indicator' : 'I1',
					'name' : 'gross Premiums',
					'field' : 'grossPremiums',
					'type' : 'insurance'
				},
				{
					'indicator' : 'I2',
					'name' : 'net Premiums',
					'field' : 'netPremiums',
					'type' : 'insurance'
				},
				{
					'indicator' : 'I3',
					'name' : 'claims',
					'field' : 'claims',
					'type' : 'insurance'
				},
				{
					'indicator' : 'I4',
					'name' : 'paid Claims',
					'field' : 'paidClaims',
					'type' : 'insurance'
				},
				{
					'indicator' : 'I5',
					'name' : 'increase In Provisions For Claims',
					'field' : 'increaseInProvisionsForClaims',
					'type' : 'insurance'
				},
				{
					'indicator' : 'I6',
					'name' : 'distribution Fees',
					'field' : 'distributionFees',
					'type' : 'insurance'
				},
				{
					'indicator' : 'I7',
					'name' : 'reinsurance Balance',
					'field' : 'reinsuranceBalance',
					'type' : 'insurance'
				},
				{
					'indicator' : 'I8',
					'name' : 'net Technical Margin',
					'field' : 'netTechnicalMargin',
					'type' : 'insurance'
				},
				{
					'indicator' : 'I9',
					'name' : 'operating Costs',
					'field' : 'operatingCosts',
					'type' : 'insurance'
				},
				{
					'indicator' : 'I10',
					'name' : 'net Financial Revenues',
					'field' : 'netFinancialRevenues',
					'type' : 'insurance'
				},
				{
					'indicator' : 'I11',
					'name' : 'operating Income',
					'field' : 'operatingIncome',
					'type' : 'insurance'
				},
				{
					'indicator' : 'I12',
					'name' : 'net Result',
					'field' : 'netResult',
					'type' : 'insurance'
				},
				{
					'indicator' : 'I13',
					'name' : 'equity',
					'field' : 'equity',
					'type' : 'insurance'
				},
				{
					'indicator' : 'I14',
					'name' : 'share Capital',
					'field' : 'shareCapital',
					'type' : 'insurance'
				},
				{
					'indicator' : 'I15',
					'name' : 'reserves',
					'field' : 'reserves',
					'type' : 'insurance'
				},
				{
					'indicator' : 'I16',
					'name' : 'placements',
					'field' : 'placements',
					'type' : 'insurance'
				},
				{
					'indicator' : 'I17',
					'name' : 'underwriting Liabilities',
					'field' : 'underwritingLiabilities',
					'type' : 'insurance'
				},
				{
					'indicator' : 'I18',
					'name' : 'roe',
					'field' : 'roe',
					'type' : 'insurance'
				},
				{
					'indicator' : 'I19',
					'name' : 'premiums Growth',
					'field' : 'premiumsGrowth',
					'type' : 'insurance'
				},
				{
					'indicator' : 'I20',
					'name' : 'claims To Premiums',
					'field' : 'claimsToPremiums',
					'type' : 'insurance'
				},
				{
					'indicator' : 'I21',
					'name' : 'ratios Distribution Fees',
					'field' : 'ratiosDistributionFees',
					'type' : 'insurance'
				},
				{
					'indicator' : 'I22',
					'name' : 'ratio Operating Costs',
					'field' : 'ratioOperatingCosts',
					'type' : 'insurance'
				},
				{
					'indicator' : 'I23',
					'name' : 'combined Ratio',
					'field' : 'combinedRatio',
					'type' : 'insurance'
				},
				{
					'indicator' : 'I124',
					'name' : 'reinsurance Ceded',
					'field' : 'reinsuranceCeded',
					'type' : 'insurance'
				},
				{
					'indicator' : 'I25',
					'name' : 'share Of Reinsurers',
					'field' : 'shareOfReinsurers',
					'type' : 'insurance'
				},
				{
					'indicator' : 'I126',
					'name' : 'return On Placements',
					'field' : 'returnOnPlacements',
					'type' : 'insurance'
				},
				{
					'indicator' : 'I27',
					'name' : 'underwriting Liabilities Coverage',
					'field' : 'underWritingLiabilitiesCoverage',
					'type' : 'insurance'
				},
				{
					'indicator' : 'I28',
					'name' : 'solvency Margin',
					'field' : 'solvencyMargin',
					'type' : 'insurance'
				},
				{
					'indicator' : 'I29',
					'name' : 'fixed Assets',
					'field' : 'fixedAssets',
					'type' : 'classic'
				},
				{
					'indicator' : 'I30',
					'name' : 'intangible Assets',
					'field' : 'intangibleAssets',
					'type' : 'classic'
				},
				{
					'indicator' : 'I31',
					'name' : 'tangible Assets',
					'field' : 'tangibleAssets',
					'type' : 'classic'
				},
				{
					'indicator' : 'I32',
					'name' : 'financial Assets',
					'field' : 'financialAssets',
					'type' : 'classic'
				},
				{
					'indicator' : 'I33',
					'name' : 'other Non Current Assets',
					'field' : 'otherNonCurrentAssets',
					'type' : 'classic'
				},
				{
					'indicator' : 'I34',
					'name' : 'total Non Current Assets',
					'field' : 'totalNonCurrentAssets',
					'type' : 'classic'
				},
				{
					'indicator' : 'I35',
					'name' : 'stocks',
					'field' : 'stocks',
					'type' : 'classic'
				},
				{
					'indicator' : 'I36',
					'name' : 'receivables',
					'field' : 'receivables',
					'type' : 'classic'
				},
				{
					'indicator' : 'I37',
					'name' : 'other Current Assets',
					'field' : 'otherCurrentAssets',
					'type' : 'classic'
				},
				{
					'indicator' : 'I38',
					'name' : 'cash Equivalents',
					'field' : 'cashEquivalents',
					'type' : 'classic'
				},
				{
					'indicator' : 'I39',
					'name' : 'total Assets',
					'field' : 'totalAssets',
					'type' : 'classic'
				},
				{
					'indicator' : 'I40',
					'name' : 'share Capital',
					'field' : 'shareCapital',
					'type' : 'classic'
				},
				{
					'indicator' : 'I41',
					'name' : 'reserves',
					'field' : 'reserves',
					'type' : 'classic'
				},
				{
					'indicator' : 'I42',
					'name' : 'income Surplus',
					'field' : 'incomeSurplus',
					'type' : 'classic'
				},
				{
					'indicator' : 'I43',
					'name' : 'net Income Of The Period',
					'field' : 'netIncomeOfThePeriod',
					'type' : 'classic'
				},
				{
					'indicator' : 'I44',
					'name' : 'total Shareholders Funds',
					'field' : 'totalShareholdersFunds',
					'type' : 'classic'
				},
				{
					'indicator' : 'I45',
					'name' : 'non Controlling Interests',
					'field' : 'nonControllingInterests',
					'type' : 'classic'
				},
				{
					'indicator' : 'I46',
					'name' : 'long Term Loans',
					'field' : 'longTermLoans',
					'type' : 'classic'
				},
				{
					'indicator' : 'I47',
					'name' : 'provisions',
					'field' : 'provisions',
					'type' : 'classic'
				},
				{
					'indicator' : 'I48',
					'name' : 'suppliers',
					'field' : 'suppliers',
					'type' : 'classic'
				},
				{
					'indicator' : 'I49',
					'name' : 'other Current Liabilities',
					'field' : 'otherCurrentLiabilities',
					'type' : 'classic'
				},
				{
					'indicator' : 'I50',
					'name' : 'overdraft And Short Term Loans',
					'field' : 'overdraftAndShortTermLoans',
					'type' : 'classic'
				},
				{
					'indicator' : 'I51',
					'name' : 'total Liabilities',
					'field' : 'totalLiabilities',
					'type' : 'classic'
				},
				{
					'indicator' : 'I52',
					'name' : 'total Shareholders Funds Liabilities',
					'field' : 'totalShareholdersFundsLiabilities',
					'type' : 'classic'
				},
				{
					'indicator' : 'I53',
					'name' : 'revenues',
					'field' : 'revenues',
					'type' : 'classic'
				},
				{
					'indicator' : 'I54',
					'name' : 'cost Of Goods',
					'field' : 'costOfGoods',
					'type' : 'classic'
				},
				{
					'indicator' : 'I56',
					'name' : 'changes In Inventories',
					'field' : 'changesInInventories',
					'type' : 'classic'
				},
				{
					'indicator' : 'I57',
					'name' : 'gross Margin',
					'field' : 'grossMargin',
					'type' : 'classic'
				},
				{
					'indicator' : 'I58',
					'name' : 'salaries',
					'field' : 'salaries',
					'type' : 'classic'
				},
				{
					'indicator' : 'I59',
					'name' : 'other Operation Expenses',
					'field' : 'otherOperationExpenses',
					'type' : 'classic'
				},
				{
					'indicator' : 'I60',
					'name' : 'depreciation And Amortization Cost',
					'field' : 'depreciationAndAmortizationCost',
					'type' : 'classic'
				},
				{
					'indicator' : 'I61',
					'name' : 'ebit',
					'field' : 'ebit',
					'type' : 'classic'
				},
				{
					'indicator' : 'I62',
					'name' : 'financial Costs',
					'field' : 'financialCosts',
					'type' : 'classic'
				},
				{
					'indicator' : 'I63',
					'name' : 'financial Income',
					'field' : 'financialIncome',
					'type' : 'classic'
				},
				{
					'indicator' : 'I64',
					'name' : 'ordinary Losses',
					'field' : 'ordinaryLosses',
					'type' : 'classic'
				},
				{
					'indicator' : 'I65',
					'name' : 'ordinary Gains',
					'field' : 'ordinaryGains',
					'type' : 'classic'
				},
				{
					'indicator' : 'I66',
					'name' : 'profit Before Taxes',
					'field' : 'profitBeforeTaxes',
					'type' : 'classic'
				},
				{
					'indicator' : 'I67',
					'name' : 'taxes',
					'field' : 'taxes',
					'type' : 'classic'
				},
				{
					'indicator' : 'I68',
					'name' : 'profit Of The Year',
					'field' : 'profitOfTheYear',
					'type' : 'classic'
				},
				{
					'indicator' : 'I69',
					'name' : 'minority Interests',
					'field' : 'minorityInterests',
					'type' : 'classic'
				},
				{
					'indicator' : 'I70',
					'name' : 'profit Of The Year After Interests',
					'field' : 'profitOfTheYearAfterInterests',
					'type' : 'classic'
				},
				{
					'indicator' : 'I71',
					'name' : 'gross Profit Margin',
					'field' : 'grossProfitMargin',
					'type' : 'classic'
				},
				{
					'indicator' : 'I72',
					'name' : 'ebitda',
					'field' : 'ebitda',
					'type' : 'classic'
				},
				{
					'indicator' : 'I73',
					'name' : 'ebitda Margin',
					'field' : 'ebitdaMargin',
					'type' : 'classic'
				},
				{
					'indicator' : 'I74',
					'name' : 'profit Margin',
					'field' : 'profitMargin',
					'type' : 'classic'
				},
				{
					'indicator' : 'I75',
					'name' : 'working Capital',
					'field' : 'workingCapital',
					'type' : 'classic'
				},
				{
					'indicator' : 'I76',
					'name' : 'working Capital Needs',
					'field' : 'workingCapitalNeeds',
					'type' : 'classic'
				},
				{
					'indicator' : 'I77',
					'name' : 'treasury',
					'field' : 'treasury',
					'type' : 'classic'
				},
				{
					'indicator' : 'I78',
					'name' : 'debt To Equity Ratio',
					'field' : 'debtToEquityRatio',
					'type' : 'classic'
				},
				{
					'indicator' : 'I79',
					'name' : 'return On Equity',
					'field' : 'returnOnEquity',
					'type' : 'classic'
				},
				{
					'indicator' : 'I80',
					'name' : 'return On Assets',
					'field' : 'returnOnAssets',
					'type' : 'classic'
				},
				{
					'indicator' : 'I81',
					'name' : 'net Equity Funds',
					'field' : 'netEquityFunds',
					'type' : 'classic'
				},
				{
					'indicator' : 'I82',
					'name' : 'net Debt',
					'field' : 'netDebt',
					'type' : 'classic'
				},
				{
					'indicator' : 'I83',
					'name' : 'net Debt Ebitda',
					'field' : 'netDebtEbitda',
					'type' : 'classic'
				},
				{
					'indicator' : 'I84',
					'name' : 'total Assets',
					'field' : 'totalAssets',
					'type' : 'banking'
				},
				{
					'indicator' : 'I85',
					'name' : 'net Equity',
					'field' : 'netEquity',
					'type' : 'banking'
				},
				{
					'indicator' : 'I86',
					'name' : 'gross Loan Portfolio',
					'field' : 'grossLoanPortfolio',
					'type' : 'banking'
				},
				{
					'indicator' : 'I87',
					'name' : 'par Or Non Performing Loans',
					'field' : 'parOrNonPerformingLoans',
					'type' : 'banking'
				},
				{
					'indicator' : 'I88',
					'name' : 'loss Loan Reserve',
					'field' : 'lossLoanReserve',
					'type' : 'banking'
				},
				{
					'indicator' : 'I89',
					'name' : 'net Loan Portfolio',
					'field' : 'netLoanPortfolio',
					'type' : 'banking'
				},
				{
					'indicator' : 'I90',
					'name' : 'international Loans And Lines',
					'field' : 'internationalLoansAndLines',
					'type' : 'banking'
				},
				{
					'indicator' : 'I91',
					'name' : 'local Institutional Deposits',
					'field' : 'localInstitutionalDeposits',
					'type' : 'banking'
				},
				{
					'indicator' : 'I92',
					'name' : 'individual Deposits And Savings',
					'field' : 'individualDepositsAndSavings',
					'type' : 'banking'
				},
				{
					'indicator' : 'I93',
					'name' : 'off Balance Sheet Guarantees',
					'field' : 'offBalanceSheetGuarantees',
					'type' : 'banking'
				},
				{
					'indicator' : 'I94',
					'name' : 'profit After Taxes',
					'field' : 'profitAfterTaxes',
					'type' : 'banking'
				},
				{
					'indicator' : 'I95',
					'name' : 'gross Interest Income',
					'field' : 'grossInterestIncome',
					'type' : 'banking'
				},
				{
					'indicator' : 'I96',
					'name' : 'gross Interest Expense',
					'field' : 'grossInterestExpense',
					'type' : 'banking'
				},
				{
					'indicator' : 'I97',
					'name' : 'net Interest Income',
					'field' : 'netInterestIncome',
					'type' : 'banking'
				},
				{
					'indicator' : 'I98',
					'name' : 'net Banking Income',
					'field' : 'netBankingIncome',
					'type' : 'banking'
				},
				{
					'indicator' : 'I99',
					'name' : 'operating Expense',
					'field' : 'operatingExpense',
					'type' : 'banking'
				},
				{
					'indicator' : 'I100',
					'name' : 'cost Of Risk',
					'field' : 'costOfRisk',
					'type' : 'banking'
				},
				{
					'indicator' : 'I101',
					'name' : 'return On Assets',
					'field' : 'returnOnAssets',
					'type' : 'banking'
				},
				{
					'indicator' : 'I102',
					'name' : 'return On Equity',
					'field' : 'returnOnEquity',
					'type' : 'banking'
				},
				{
					'indicator' : 'I103',
					'name' : 'deposits Loans',
					'field' : 'depositsLoans',
					'type' : 'banking'
				},
				{
					'indicator' : 'I104',
					'name' : 'car',
					'field' : 'car',
					'type' : 'banking'
				},
				{
					'indicator' : 'I105',
					'name' : 'par Or Npl',
					'field' : 'parOrNpl',
					'type' : 'banking'
				},
				{
					'indicator' : 'I106',
					'name' : 'coverage Ratio',
					'field' : 'coverageRatio',
					'type' : 'banking'
				},
				{
					'indicator' : 'I107',
					'name' : 'other Banking Income',
					'field' : 'otherBankingIncome',
					'type' : 'banking'
				},
				{
					'indicator' : 'I108',
					'name' : 'cost To Income Ratio',
					'field' : 'costToIncomeRatio',
					'type' : 'banking'
				},
				{
					'indicator' : 'I109',
					'name' : 'cost Of Risk Or Net Banking Income',
					'field' : 'costOfRiskOrNetBankingIncome',
					'type' : 'banking'
				},
				{
					'indicator' : 'I110',
					'name' : '# Lending Rate',
					'field' : 'averageLendingRate',
					'type' : 'banking'
				},
				{
					'indicator' : 'I111',
					'name' : '# Cost Of Funding',
					'field' : 'averageCostOfFunding',
					'type' : 'banking'
				},
				{
					'indicator' : 'I112',
					'name' : '# Of Outstanding Loans',
					'field' : 'averageOfOutstandingLoans',
					'type' : 'banking'
				},
				{
					'indicator' : 'I113',
					'name' : '# Of Individual Deposit And Savings Accounts',
					'field' : 'averageOfIndividualDepositAndSavingsAccounts',
					'type' : 'banking'
				},
				{
					'indicator' : 'I114',
					'name' : '# Of Employees',
					'field' : 'averageOfEmployees',
					'type' : 'banking'
				},
				{
					'indicator' : 'I115',
					'name' : '# Of Branches And Outlets',
					'field' : 'averageOfBranchesAndOutlets',
					'type' : 'banking'
				},
				{
					'indicator' : 'I116',
					'name' : 'total Cost Of Technical Assistance',
					'field' : 'totalCostOfTechnicalAssistance',
					'type' : 'banking'
				},
				{
					'indicator' : 'I117',
					'name' : 'grants Received Through Holding',
					'field' : 'grantsReceivedThroughHolding',
					'type' : 'banking'
				},
				{
					'indicator' : 'I118',
					'name' : 'grants Received Directly By Company',
					'field' : 'grantsReceivedDirectlyByCompany',
					'type' : 'banking'
				},
				{
					'indicator' : 'I119',
					'name' : 'technical Assistance Coverage By Grants',
					'field' : 'technicalAssistanceCoverageByGrants',
					'type' : 'banking'
				},
	
			]}
		}
	}]
)