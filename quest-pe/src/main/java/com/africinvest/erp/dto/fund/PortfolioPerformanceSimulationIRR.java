package com.africinvest.erp.dto.fund;

import com.africinvest.erp.domain.deal.PortfolioPerformanceSimulation;
import com.africinvest.erp.domain.fund.PartialCashflow;
import com.africinvest.erp.domain.parameter.Currency;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class PortfolioPerformanceSimulationIRR {

  private Currency currency;

  private PortfolioPerformanceSimulation portfolioPerformance;

  private List<PartialCashflow> partialCashflows = new ArrayList<PartialCashflow>();

  private List<PartialCashflow> unrealizedPartialCashflows = new ArrayList<PartialCashflow>();

  private List<PartialCashflow> allPartialCashflows = new ArrayList<PartialCashflow>();

  public PortfolioPerformanceSimulationIRR() {
    portfolioPerformance = new PortfolioPerformanceSimulation();
  }
}
