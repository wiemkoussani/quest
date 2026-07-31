package com.africinvest.erp.domain.financial;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class FinancialInsurance extends Financial {

  @Column
  private Double claimsToPremiums;

  @Column
  private Double combinedRatio;

  @Column
  private Double claims;

  @Column
  private Double distributionFees;

  @Column
  private Double equity;

  @Column
  private Double grossPremiums;

  @Column
  private Double increaseInProvisionsForClaims;

  @Column
  private Double netPremiums;

  @Column
  private Double netFinancialRevenues;

  @Column
  private Double netTechnicalMargin;

  @Column
  private Double netResult;

  @Column
  private Double operatingCosts;

  @Column
  private Double operatingIncome;

  @Column
  private Double placements;

  @Column
  private Double paidClaims;

  @Column
  private Double premiumsGrowth;

  @Column
  private Double reserves;

  @Column
  private Double reinsuranceBalance;

  @Column
  private Double ratiosDistributionFees;

  @Column
  private Double ratioOperatingCosts;

  @Column
  private Double returnOnPlacements;

  @Column
  private Double reinsuranceCeded;

  @Column
  private Double roe;

  @Column
  private Double shareCapital;

  @Column
  private Double solvencyMargin;

  @Column
  private Double shareOfReinsurers;

  @Column
  private Double underwritingLiabilitiesCoverage;

  @Column
  private Double underwritingLiabilities;
}
