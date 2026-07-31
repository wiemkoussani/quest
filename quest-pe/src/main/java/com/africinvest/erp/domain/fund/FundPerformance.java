package com.africinvest.erp.domain.fund;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FundPerformance {

  private Float dpi;

  private Double distributed;

  private Double fairValue;

  private Double grossIrr;

  private Double netIrr;

  private Double paidIn;

  private Float rvpi;

  private Double residualValue;

  private Float tvpi;

  private Double totalValue;

  private Double totalCommitted;

  private Double navAL;

  private Double remainingAvailbleForDrowdown;

  private Double investedInPortfolioCompanies;

  private Double additionalCommitmentToPortfolioCompanies;

  private Double totalInvestedInPortfolioCompanies;

  private Double netCapitalContributed;

  private Double additionalPlannedForFollowOnInvestments;

  private Double netOperatingExpenses;

  private Double realizedPortfolioGainsLosses;

  private Double unrealizedPortfolioGainsLosses;

  private Double navPTF;

  private Double contignementLiabilities;

  private Double otherAssets;

  private Double liabilities;
}
