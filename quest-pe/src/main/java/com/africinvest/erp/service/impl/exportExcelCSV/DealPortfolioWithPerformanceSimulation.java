package com.africinvest.erp.service.impl.exportExcelCSV;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.PortfolioPerformanceSimulation;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DealPortfolioWithPerformanceSimulation {

  private Deal deal;

  private PortfolioPerformanceSimulation performance;

  public DealPortfolioWithPerformanceSimulation(Deal deal,
      PortfolioPerformanceSimulation performance) {
    super();
    this.deal = deal;
    this.performance = performance;
  }


}
