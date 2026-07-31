package com.africinvest.erp.dto.fund;

import com.africinvest.erp.domain.financial.ComprehensiveIncomeStatement;
import com.africinvest.erp.domain.fund.ValuationHistory;
import com.africinvest.utils.NumberUtils;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FundSummaryCisIndicators {

  private double transactionCost;
  private double totalOperatingExpenses;
  private double realizedGainsLosses;
  private double interestIncome;
  private double dividendIncome;
  private double foreignExchangeDifference;
  private double equalisationIncome;
  private double otherNetChangesInFvOfFinancialAssets;
  private double netOperatingExpenses;
  private double realizedPtfGL;
  private double unrealizedPtfGL;
  private double navPTF;

  public FundSummaryCisIndicators() {

  }

  public FundSummaryCisIndicators(ComprehensiveIncomeStatement cis,
      ValuationHistory lastValuationHistory) {
    this();
    if (cis != null) {
      transactionCost = NumberUtils.getDoubleOrZero(cis.getTransactionCost());
      totalOperatingExpenses = NumberUtils.getDoubleOrZero(cis.getTotalOperatingExpenses());
      realizedGainsLosses = NumberUtils.getDoubleOrZero(cis.getRealizedGainLoss());
      interestIncome = NumberUtils.getDoubleOrZero(cis.getInterestIncome());
      dividendIncome = NumberUtils.getDoubleOrZero(cis.getDividendIncome());
      foreignExchangeDifference = NumberUtils.getDoubleOrZero(cis.getForeignExchangeDifference());
      equalisationIncome = NumberUtils.getDoubleOrZero(cis.getEqualisationIncome());
      otherNetChangesInFvOfFinancialAssets = NumberUtils.getDoubleOrZero(
          cis.getOtherNetChangesOfFinancialAssets());
    }
    if (lastValuationHistory != null) {
      netOperatingExpenses = NumberUtils.getDoubleOrZero(
          lastValuationHistory.getNetOperatingExpenses());
      realizedGainsLosses = NumberUtils.getDoubleOrZero(
          lastValuationHistory.getRealizedPortfolioGainsLosses());
      unrealizedPtfGL = NumberUtils.getDoubleOrZero(
          lastValuationHistory.getUnrealizedPortfolioGainsLosses());
    }
  }
}
