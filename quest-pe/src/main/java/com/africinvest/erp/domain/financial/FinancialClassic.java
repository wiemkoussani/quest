package com.africinvest.erp.domain.financial;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class FinancialClassic extends Financial {

  @Column
  private Double costOfGoods;

  @Column
  private Double cashEquivalents;

  @Column
  private Double changesInInventories;

  @Column
  private Double debtToEquityRatio;

  @Column
  private Double depreciationAndAmortizationCost;

  @Column
  private Double ebit;

  @Column
  private Double ebitdaMargin;

  @Column
  private Double ebitda;

  @Column
  private Double fixedAssets;

  @Column
  private Double financialAssets;

  @Column
  private Double financialCosts;

  @Column
  private Double financialIncome;

  @Column
  private Double grossProfitMargin;

  @Column
  private Double grossMargin;

  @Column
  private Double incomeSurplus;

  @Column
  private Double intangibleAssets;

  @Column
  private Double longTermLoans;

  @Column
  private Double minorityInterests;

  @Column
  private Double netIncomeOfThePeriod;

  @Column
  private Double nonControllingInterests;

  @Column
  private Double netEquityFunds;

  @Column
  private Double netDebt;

  @Column
  private Double otherCurrentLiabilities;

  @Column
  private Double otherCurrentAssets;

  @Column
  private Double otherNonCurrentAssets;

  @Column
  private Double overdraftAndShortTermLoans;

  @Column
  private Double otherOperationExpenses;

  @Column
  private Double ordinaryLosses;

  @Column
  private Double ordinaryGains;

  @Column
  private Double provisions;

  @Column
  private Double profitBeforeTaxes;

  @Column
  private Double profitOfTheYear;

  @Column
  private Double profitOfTheYearAfterInterests;

  @Column
  private Double profitMargin;

  @Column
  private Double netDebtEbitda;

  @Column
  private Double revenues;

  @Column
  private Double returnOnEquity;

  @Column
  private Double reserves;

  @Column
  private Double receivables;

  @Column
  private Double returnOnAssets;

  @Column
  private Double suppliers;

  @Column
  private Double shareCapital;

  @Column
  private Double stocks;

  @Column
  private Double salaries;

  @Column
  private Double treasury;

  @Column
  private Double tangibleAssets;

  @Column
  private Double treasuryCashEq;

  @Column
  private Double totalShareholdersFunds;

  @Column
  private Double totalAssets;

  @Column
  private Double taxes;

  @Column
  private Double totalLiabilities;

  @Column
  private Double totalShareholdersFundsLiabilities;

  @Column
  private Double totalNonCurrentAssets;

  @Column
  private Double workingCapital;

  @Column
  private Double workingCapitalNeeds;
}
