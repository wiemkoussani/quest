package com.africinvest.erp.dto.fund;

import com.africinvest.erp.domain.deal.PortfolioPerformanceSimulation;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ReportingMetrics {

  private double totalInvested;
  private double totalCostOfExited;
  private double overallCapitalGain;
  private float overallGrossMultiple;
  private float grossMultipleOfExits;
  private double fmvRemaining;
  private double realizedProceeds;
  private double companiesNumber;
  private double currentCompaniesNumber;
  private double exitedCompaniesNumber;

  public ReportingMetrics() {
  }

  public ReportingMetrics(PortfolioPerformanceSimulation simulation) {
    this.setTotalInvested(simulation.getTotalInvested());
    this.setTotalCostOfExited(simulation.getCostOfExited());
    this.setRealizedProceeds(simulation.getRealizedProceeds());
    this.setFmvRemaining(simulation.getFmv());
    this.setOverallGrossMultiple(simulation.getOverallCostMultiple());
    this.setOverallCapitalGain(simulation.getOverallCapitalGain());
    this.setGrossMultipleOfExits(simulation.getUnrealizedCostMultiple());

  }
}
