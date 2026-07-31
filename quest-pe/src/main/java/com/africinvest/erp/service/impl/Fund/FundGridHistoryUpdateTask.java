package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.service.Fund.IFundGridHistoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FundGridHistoryUpdateTask implements Runnable {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private IFundGridHistoryService fundGridHistoryService;

  public FundGridHistoryUpdateTask(IFundGridHistoryService fundGridHistoryService) {
    this.fundGridHistoryService = fundGridHistoryService;
  }

  @Override
  public void run() {
    try {
      System.out.println("UPDATING FUND GRID");
      fundGridHistoryService.generateAndSaveAllFundGridHistories();
    } catch (Exception e) {
      logger.error("An error occurred", e);
    }
  }
}
