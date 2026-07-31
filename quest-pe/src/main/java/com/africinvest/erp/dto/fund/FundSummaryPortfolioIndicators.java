package com.africinvest.erp.dto.fund;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FundSummaryPortfolioIndicators {

  private double totalInvested;
  private double grossIrr;
  private double fairValue;

  public FundSummaryPortfolioIndicators() {

  }
}
