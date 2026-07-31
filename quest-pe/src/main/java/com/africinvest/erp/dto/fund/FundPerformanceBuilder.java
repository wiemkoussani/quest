package com.africinvest.erp.dto.fund;

import com.africinvest.erp.domain.fund.FundPerformance;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FundPerformanceBuilder {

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

  private FundPerformance fundPerformance;

  public FundPerformanceBuilder dpi(float dpi) {
    this.dpi = dpi;
    return this;
  }

  public FundPerformanceBuilder distributed(Double distributed) {
    this.distributed = distributed;
    return this;
  }

  public FundPerformanceBuilder fairValue(Double fairValue) {
    this.fairValue = fairValue;
    return this;
  }

  public FundPerformanceBuilder grossIrr(Double grossIrr) {
    this.grossIrr = grossIrr;
    return this;
  }

  public FundPerformanceBuilder netIrr(Double netIrr) {
    this.netIrr = netIrr;
    return this;
  }

  public FundPerformanceBuilder paidIn(Double paidIn) {
    this.paidIn = paidIn;
    return this;
  }

  public FundPerformanceBuilder rvpi(Float rvpi) {
    this.rvpi = rvpi;
    return this;
  }

  public FundPerformanceBuilder residualValue(Double residualValue) {
    this.residualValue = residualValue;
    return this;
  }

  public FundPerformanceBuilder tvpi(Float tvpi) {
    this.tvpi = tvpi;
    return this;
  }

  public FundPerformanceBuilder totalValue(Double totalValue) {
    this.totalValue = totalValue;
    return this;
  }

  public FundPerformanceBuilder totalCommitted(Double totalCommitted) {
    this.totalCommitted = totalCommitted;
    return this;
  }

  public FundPerformanceBuilder navAL(Double navAL) {
    this.navAL = navAL;
    return this;
  }

  public FundPerformanceBuilder remainingAvailbleForDrowdown(Double remainingAvailbleForDrowdown) {
    this.remainingAvailbleForDrowdown = remainingAvailbleForDrowdown;
    return this;
  }

  public FundPerformanceBuilder investedInPortfolioCompanies(Double investedInPortfolioCompanies) {
    this.investedInPortfolioCompanies = investedInPortfolioCompanies;
    return this;
  }

  public FundPerformanceBuilder additionalCommitmentToPortfolioCompanies(
      Double additionalCommitmentToPortfolioCompanies) {
    this.additionalCommitmentToPortfolioCompanies = additionalCommitmentToPortfolioCompanies;
    return this;
  }

  public FundPerformanceBuilder totalInvestedInPortfolioCompanies(
      Double totalInvestedInPortfolioCompanies) {
    this.totalInvestedInPortfolioCompanies = totalInvestedInPortfolioCompanies;
    return this;
  }

  public FundPerformanceBuilder netCapitalContributed(Double netCapitalContributed) {
    this.netCapitalContributed = netCapitalContributed;
    return this;
  }

  public FundPerformanceBuilder additionalPlannedForFollowOnInvestments(
      Double additionalPlannedForFollowOnInvestments) {
    this.additionalPlannedForFollowOnInvestments = additionalPlannedForFollowOnInvestments;
    return this;
  }

  public FundPerformanceBuilder netOperatingExpenses(Double netOperatingExpenses) {
    this.netOperatingExpenses = netOperatingExpenses;
    return this;
  }

  public FundPerformanceBuilder realizedPortfolioGainsLosses(Double realizedPortfolioGainsLosses) {
    this.realizedPortfolioGainsLosses = realizedPortfolioGainsLosses;
    return this;
  }

  public FundPerformanceBuilder unrealizedPortfolioGainsLosses(
      Double unrealizedPortfolioGainsLosses) {
    this.unrealizedPortfolioGainsLosses = unrealizedPortfolioGainsLosses;
    return this;
  }

  public FundPerformanceBuilder navPTF(Double navPTF) {
    this.navPTF = navPTF;
    return this;
  }

  public FundPerformanceBuilder contignementLiabilities(Double contignementLiabilities) {
    this.contignementLiabilities = contignementLiabilities;
    return this;
  }

  public FundPerformanceBuilder otherAssets(Double otherAssets) {
    this.otherAssets = otherAssets;
    return this;
  }

  public FundPerformanceBuilder liabilities(Double liabilities) {
    this.liabilities = liabilities;
    return this;
  }

  public FundPerformance build() {
    FundPerformance fundPerformance = new FundPerformance();
    fundPerformance.setDpi(dpi);
    fundPerformance.setDistributed(distributed);
    fundPerformance.setFairValue(fairValue);
    fundPerformance.setGrossIrr(grossIrr);
    fundPerformance.setNetIrr(netIrr);
    fundPerformance.setPaidIn(paidIn);
    fundPerformance.setRvpi(rvpi);
    fundPerformance.setResidualValue(residualValue);
    fundPerformance.setTvpi(tvpi);
    fundPerformance.setTotalValue(totalValue);
    fundPerformance.setTotalCommitted(totalCommitted);
    fundPerformance.setNavAL(navAL);
    fundPerformance.setRemainingAvailbleForDrowdown(remainingAvailbleForDrowdown);
    fundPerformance.setInvestedInPortfolioCompanies(investedInPortfolioCompanies);
    fundPerformance.setAdditionalCommitmentToPortfolioCompanies(
        additionalCommitmentToPortfolioCompanies);
    fundPerformance.setTotalInvestedInPortfolioCompanies(totalInvestedInPortfolioCompanies);
    fundPerformance.setNetCapitalContributed(netCapitalContributed);
    fundPerformance.setAdditionalPlannedForFollowOnInvestments(
        additionalPlannedForFollowOnInvestments);
    fundPerformance.setNetOperatingExpenses(netOperatingExpenses);
    fundPerformance.setRealizedPortfolioGainsLosses(realizedPortfolioGainsLosses);
    fundPerformance.setUnrealizedPortfolioGainsLosses(unrealizedPortfolioGainsLosses);
    fundPerformance.setNavPTF(navPTF);
    fundPerformance.setContignementLiabilities(contignementLiabilities);
    fundPerformance.setOtherAssets(otherAssets);
    fundPerformance.setLiabilities(liabilities);
    return fundPerformance;
  }
}
