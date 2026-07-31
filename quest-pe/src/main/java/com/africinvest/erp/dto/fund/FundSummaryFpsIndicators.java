package com.africinvest.erp.dto.fund;

import com.africinvest.erp.domain.financial.FinancialPositionStatement;
import com.africinvest.utils.NumberUtils;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FundSummaryFpsIndicators {

  private double receivablesAndRepayments;
  private double capitalisationOfFormationExpenses;
  private double cashAndCashEquivalents;
  private double otherAssets;
  private double liabilities;
  private double navAl;

  public FundSummaryFpsIndicators() {
  }

  public FundSummaryFpsIndicators(FinancialPositionStatement fps) {
    this();
    if (fps != null) {
      receivablesAndRepayments = NumberUtils.getDoubleOrZero(fps.getReceivablesAndRepayments());
      capitalisationOfFormationExpenses = NumberUtils.getDoubleOrZero(
          fps.getCapitalisationOfFormationExpenses());
      cashAndCashEquivalents = NumberUtils.getDoubleOrZero(fps.getCashAndCashEquivalents());
      liabilities = NumberUtils.getDoubleOrZero(fps.getTotalLiabilities());

    }
  }
}
