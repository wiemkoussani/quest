package com.africinvest.erp.dto.shareholding;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
public class ShareholdingStats {

  private float totalCommitmentPortion;
  private float totalCommitmentPortionWithinFund;

  private double distributed;

  private double paidIn;

  private double residualValue;

  private Date residualValueDate;

  private double totalCommitment;

  private double dpi;

  private double rvpi;

  private double tvpi;

  private double totalDrawn;

  private double totalRemaining;

  private double cumulativeIssuedNbOfShares;

  private double cumulativeRedeemedNbOfShares;

  private double cumulativeDrawdownContribution;

  private double cumulativeRecallableDistribution;

  private double cumulativeNonRecallableDistribution;

  private double cumulativeDividendsDistribution;

  private double cumulativeDistribution;


}
