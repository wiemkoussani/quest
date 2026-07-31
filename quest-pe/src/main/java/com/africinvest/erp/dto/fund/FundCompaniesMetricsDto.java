package com.africinvest.erp.dto.fund;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FundCompaniesMetricsDto {

  private int companiesNumber;
  private int exitedNumber;
  private double totalInvested;
  private double investmentTicket;
  private double commitedCapital;

  private PortfolioPerformanceSimulationIRR simulation;

}
