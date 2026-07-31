package com.africinvest.erp.dto.notice;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DrawdownDistributionCumulativeDto {

  private Long id;

  private Double cumulativeContribution;

  private Double cumulativeDistribution;

  private Double recallable;

  private Double nonRecallable;

  private Double dividends;

  private DrawdownDto drawdown;

  public DrawdownDistributionCumulativeDto() {
  }
}
