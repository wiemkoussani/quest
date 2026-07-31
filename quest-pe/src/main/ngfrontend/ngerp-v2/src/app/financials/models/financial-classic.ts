import { Financial } from './financial';

export class FinancialClassic extends Financial {
  cashEquivalents: number;

  costOfGoods: number;

  changesInInventories: number;

  depreciationAndAmortizationCost: number;

  debtToEquityRatio: number;

  ebitda: number;

  ebit: number;

  ebitdaMargin: number;

  fixedAssets: number;

  financialAssets: number;

  financialCosts: number;

  financialIncome: number;

  grossProfitMargin: number;

  grossMargin: number;

  incomeSurplus: number;

  intangibleAssets: number;

  longTermLoans: number;

  minorityInterests: number;

  netIncomeOfThePeriod: number;

  netEquityFunds: number;

  netDebt: number;

  netDebtEbitda: number;

  nonControllingInterests: number;

  otherCurrentAssets: number;

  otherNonCurrentAssets: number;

  otherCurrentLiabilities: number;

  otherOperationExpenses: number;

  ordinaryLosses: number;

  ordinaryGains: number;

  overdraftAndShortTermLoans: number;

  profitOfTheYear: number;

  profitBeforeTaxes: number;

  profitOfTheYearAfterInterests: number;

  profitMargin: number;

  provisions: number;

  receivables: number;

  reserves: number;

  revenues: number;

  returnOnEquity: number;

  returnOnAssets: number;

  stocks: number;

  shareCapital: number;

  private: number;

  salaries: number;

  suppliers: number;

  totalNonCurrentAssets: number;

  tangibleAssets: number;

  totalAssets: number;

  totalShareholdersFunds: number;

  totalLiabilities: number;

  totalShareholdersFundsLiabilities: number;

  treasury: number;

  treasuryCashEq: number;

  taxes: number;

  workingCapital: number;

  workingCapitalNeeds: number;

  constructor() {
    super();
    this.totalNonCurrentAssets = 0;
    this.totalAssets = 0;
  }
}
