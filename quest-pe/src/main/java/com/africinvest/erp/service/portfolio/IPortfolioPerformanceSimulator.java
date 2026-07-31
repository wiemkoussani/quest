package com.africinvest.erp.service.portfolio;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.DealProjection;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.fund.PartialCashflow;
import com.africinvest.erp.dto.deal.PortfolioPerformanceSimulationHistoryDto;
import com.africinvest.erp.dto.fund.CompanyValuationParameters;
import com.africinvest.erp.dto.fund.PortfolioPerformanceSimulationIRR;
import com.africinvest.erp.enumerations.DataFetchModeEnum;
import com.africinvest.erp.exception.IllegalStatementException;
import java.util.*;
import org.springframework.transaction.annotation.Transactional;

public interface IPortfolioPerformanceSimulator {

  public PortfolioPerformanceSimulationIRR simulatePortfolioPerformance(Deal deal,
      Date calculationDate, int lfcy,
      DataFetchModeEnum fetchMode);


  @Transactional
  /*** to be run **/
  PortfolioPerformanceSimulationHistoryDto simulatePortfolioPerformanceHistory(Long dealId,
      Date calculationDate) throws IllegalStatementException;

  @Transactional
  Set<FundCashflow> calculateDealPerformanceTotalIndicators(DealProjection deal,
      Date calculationDate,
      int lfcy, Map<String, Object> keyDatesAndAmountsMap,
      Map<String, Object> indicatorsMap);

  public PortfolioPerformanceSimulationIRR calculateDealPerformanceIndicators(Deal deal,
      Date calculationDate,
      int lfcy, DataFetchModeEnum fetchMode) throws IllegalStatementException;

  Map<String, List<PartialCashflow>> preparePartialCashflowsList(
      Collection<FundCashflow> cashflows, int lfcy,
      Date calculationDate, Map<String, Object> indicatotrsNeededForPartialCashflows);

  public CompanyValuationParameters getValutionParameters();


}
