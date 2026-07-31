package com.africinvest.erp.dto.investor;

import com.africinvest.erp.domain.deal.PortfolioPerformanceSimulation;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvestorMetrics {

  private String investorName;
  private double companiesNumber;
  private double currentCompaniesNumber;
  private double exitedCompaniesNumber;
  private double commitment;
  private double paidIn;
  private double distributed;
  private double uncalled;
  private double investorCommitments;
  private float heldPercentage;
  private float paidInPercentage;
  private double totalInvested;
  private double residualValue;
  private double fmvRemaining;
  private double realizedProceeds;
  private double totalValue;
  private double dpi;
  private double rvpi;
  private double tvpi;
  private double totalCostOfExited;
  private double netIrr;
  private double overallCapitalGain;
  private float overallGrossMultiple;
  private float grossMultipleOfExits;

  public InvestorMetrics() {
  }

  public InvestorMetrics(PortfolioPerformanceSimulation simulation) {
    this.setTotalInvested(simulation.getTotalInvested());
    this.setTotalCostOfExited(simulation.getCostOfExited());
    this.setRealizedProceeds(simulation.getRealizedProceeds());
    this.setFmvRemaining(simulation.getFmv());
    this.setOverallGrossMultiple(simulation.getOverallCostMultiple());
    this.setOverallCapitalGain(simulation.getOverallCapitalGain());
    this.setGrossMultipleOfExits(simulation.getUnrealizedCostMultiple());

  }
}
