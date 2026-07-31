package com.africinvest.erp.repository.deal;

import com.africinvest.erp.domain.deal.PortfolioPerformanceSimulationHistory;
import org.springframework.data.repository.CrudRepository;

import java.util.Date;
import java.util.List;

public interface PortfolioPerformanceSimulationHistoryRepository extends
    CrudRepository<PortfolioPerformanceSimulationHistory, Long> {


  List<PortfolioPerformanceSimulationHistory> findByPortfolioHistoryId(Long portfolioHisoryId);

  PortfolioPerformanceSimulationHistory findFirstByPortfolioHistoryIdAndCalculationDateIsLessThanEqualOrderByCalculationDateDesc(
      Long portfolioHistoryId, Date calculationDate);

  Long countByCalculationDateAndPortfolioHistoryId(Date date, Long portfolioHistoryId);

  PortfolioPerformanceSimulationHistory findFirstByPortfolioHistoryIdOrderByCalculationDateDesc(
      Long portfolioHistoryId);

  void deleteByPortfolioHistory_IdIn(List<Long> ids);

}
