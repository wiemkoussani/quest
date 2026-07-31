package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.PortfolioPerformanceSimulation;
import com.africinvest.erp.dto.fund.FundSummaryPortfolioIndicators;
import com.africinvest.erp.enumerations.DataFetchModeEnum;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.service.Fund.IFundPerformancePortfolioFormulasService;
import com.africinvest.erp.service.portfolio.IPortfolioPerformanceSimulator;
import com.africinvest.erp.service.portfolio.IPortfolioService;
import com.africinvest.utils.formatters.NumericFormatter;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class FundPerformancePortfolioFormulasServiceImpl implements
    IFundPerformancePortfolioFormulasService {

  private final IPortfolioPerformanceSimulator portfolioPerformanceSimulator;

  private final IPortfolioService portfolioService;

  private FundSummaryPortfolioIndicators fundSummaryPtf;

  private FundSummaryPortfolioIndicators calculateFairValueAndTotalInvestedOfPortfolioAtDate(
      Long fundId, Date calculationDate)
      throws IllegalStatementException {
    double fairValue = 0;
    double totalInvested = 0;

    Date date = calculationDate == null ? new Date() : calculationDate;
    List<Deal> portfolioDeals = portfolioService.findPortfolioByFundId(fundId);
    PortfolioPerformanceSimulation simulation;
    for (Deal deal : portfolioDeals) {
      simulation = portfolioPerformanceSimulator.simulatePortfolioPerformance(deal, date, 1,
              DataFetchModeEnum.DB)
          .getPortfolioPerformance();
      fairValue += simulation.getFmv();
      totalInvested += simulation.getTotalInvested();
    }
    fundSummaryPtf.setFairValue(NumericFormatter.formatAmount(fairValue));
    ;
    fundSummaryPtf.setTotalInvested(NumericFormatter.formatAmount(totalInvested));
    return fundSummaryPtf;
  }


  @Override
  public FundSummaryPortfolioIndicators calculateFundSummaryPortfolioIndicators(Long fundId,
      Date calculationDate) throws IllegalStatementException {
    fundSummaryPtf = calculateFairValueAndTotalInvestedOfPortfolioAtDate(fundId, calculationDate);
    return fundSummaryPtf;
  }

  public void initialize(FundSummaryPortfolioIndicators fundSummaryPtf) {
    this.fundSummaryPtf = fundSummaryPtf;
    ;
  }

}
