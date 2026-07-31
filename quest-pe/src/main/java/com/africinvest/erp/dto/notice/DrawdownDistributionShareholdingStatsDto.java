package com.africinvest.erp.dto.notice;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DrawdownDistributionShareholdingStatsDto {

  private Long id;

  private Double sharesIssued;

  private Double numberOfShares;

  private Double percentage;

  private Double shareValuePerUnit;

  private DrawdownDto drawdown;

  public DrawdownDistributionShareholdingStatsDto() {
  }
}
