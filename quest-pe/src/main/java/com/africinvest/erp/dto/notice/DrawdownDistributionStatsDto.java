package com.africinvest.erp.dto.notice;

import com.africinvest.erp.dto.investor.InvestorNameDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DrawdownDistributionStatsDto {

  private Long id;

  private Double unfundedCommitment;

  private Double netCapitalContribution;

  private Double cumulativeContribution;

  private Double cumulativeDistribution;

  private Double recallable;

  private Double nonRecallable;

  private Double dividends;

  private Double sharesIssued;

  private Double numberOfShares;

  private Double percentageShareholding;

  private Double shareValuePerUnit;

  private Double equalization;

  private DrawdownDto drawdown;

  private InvestorNameDto investor;

  private Double cumulativeIssuedNbOfShares;

  private Double cumulativeRedeemedNbOfShares;

  private Double cumulativeDrawdownContribution;

  private Double cumulativeRecallableDistribution;

  private Double cumulativeNonRecallableDistribution;

  private Double cumulativeDividendsDistribution;

  public DrawdownDistributionStatsDto() {
    this.cumulativeDrawdownContribution = 0.0;
    this.cumulativeRedeemedNbOfShares = 0.0;
    this.cumulativeDrawdownContribution = 0.0;
    this.cumulativeRecallableDistribution = 0.0;
    this.cumulativeNonRecallableDistribution = 0.0;
    this.cumulativeDividendsDistribution = 0.0;
  }
}
