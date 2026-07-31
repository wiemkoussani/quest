package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.service.Deal.IDealPortfolioPerformanceHistoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DealPortfolioPerformanceHistoryUpdateTask implements Runnable {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private IDealPortfolioPerformanceHistoryService performanceHistoryService;

  public DealPortfolioPerformanceHistoryUpdateTask(
      IDealPortfolioPerformanceHistoryService performanceHistoryService) {
    this.performanceHistoryService = performanceHistoryService;
  }

  @Override
  public void run() {
    try {
      System.out.println("UPDATING DEAL PORTFOLIO");
      performanceHistoryService.generateAndSaveAllDealPortfolioPerformanceHistories();
    } catch (Exception e) {
      logger.error("An error occurred", e);
    }
  }
}
