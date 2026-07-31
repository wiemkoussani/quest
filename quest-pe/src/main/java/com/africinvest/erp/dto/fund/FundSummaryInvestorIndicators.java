package com.africinvest.erp.dto.fund;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FundSummaryInvestorIndicators {

  private double paidIn;
  private double distributed;
  private double totalCommitments;
  private double totalValue;
  private double residualValue;
  private double remainingAvailableForDrawdown;
  private double netCapitalContributed;
  private float dpi;
  private float rvpi;
  private float tvpi;

}
