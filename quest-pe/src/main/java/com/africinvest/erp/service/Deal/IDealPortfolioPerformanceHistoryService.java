package com.africinvest.erp.service.Deal;

import com.africinvest.erp.domain.deal.DealPortfolioPerformanceHistory;
import java.util.List;

public interface IDealPortfolioPerformanceHistoryService {

  List<DealPortfolioPerformanceHistory> generateAndSaveAllDealPortfolioPerformanceHistories();

}
