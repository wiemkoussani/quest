package com.africinvest.erp.service.Fund;

import com.africinvest.erp.dto.deal.PortfolioHistoryDto;
import com.africinvest.erp.dto.deal.PortfolioHistoryUpdateDto;
import com.africinvest.erp.dto.deal.PortfolioPerformanceSimulationHistoryDto;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

public interface IFundPortfolioHistoryService {
  @Transactional
  PortfolioHistoryDto updatePortfolioHistory(PortfolioHistoryUpdateDto historyDto);

  PortfolioHistoryDto getPortfolioHistory(Long dealId);

  void removePerformanceHistory(Long simulationHistoryId);

  List<PortfolioPerformanceSimulationHistoryDto> getPortfolioHitory(Long dealId);

  Boolean checkPortfolioHistoryDateExistence(Date calculationDate, Long dealId);

}
