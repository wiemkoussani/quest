package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundPerformanceUsefulCollectionsWrapper;
import com.africinvest.erp.domain.fund.PartialCashflow;
import com.africinvest.erp.dto.fund.FundGridDto;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.service.Fund.IFundPerformanceSimulator;
import java.util.Date;
import java.util.List;
import java.util.Vector;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FundPerformanceTask implements Runnable {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());

  private Date calculationDate;

  private FundPerformanceUsefulCollectionsWrapper fundPerformanceUsefulCollectionsWrapper;

  private Vector<FundGridDto> fundDtoList;

  private Long fundId;

  private Fund fund;

  private int fundIndex;

  private PartialCashflow investorCashflow;

  private IFundPerformanceSimulator fundPerformanceSimulator;

  private List<Deal> deals;

  public FundPerformanceTask(
      Date calculationDate,
      FundPerformanceUsefulCollectionsWrapper fundPerformanceUsefulCollectionsWrapper,
      Vector<FundGridDto> fundDtoList,
      Long fundId,
      int fundIndex,
      PartialCashflow investorCashflow,
      IFundPerformanceSimulator fundPerformanceSimulator) {

    this.calculationDate = calculationDate;
    this.fundPerformanceUsefulCollectionsWrapper = fundPerformanceUsefulCollectionsWrapper;
    this.fundDtoList = fundDtoList;
    this.fundId = fundId;
    this.fundIndex = fundIndex;
    this.investorCashflow = investorCashflow;
    this.fundPerformanceSimulator = fundPerformanceSimulator;
  }

  public FundPerformanceTask(
      Date calculationDate,
      FundPerformanceUsefulCollectionsWrapper fundPerformanceUsefulCollectionsWrapper,
      Vector<FundGridDto> fundDtoList,
      Fund fund,
      int fundIndex,
      PartialCashflow investorCashflow,
      IFundPerformanceSimulator fundPerformanceSimulator,
      List<Deal> deals
  ) {

    this.calculationDate = calculationDate;
    this.fundPerformanceUsefulCollectionsWrapper = fundPerformanceUsefulCollectionsWrapper;
    this.fundDtoList = fundDtoList;
    this.fund = fund;
    this.fundIndex = fundIndex;
    this.investorCashflow = investorCashflow;
    this.fundPerformanceSimulator = fundPerformanceSimulator;
    this.deals = deals;
  }

  @Override
  public void run() {
    try {
      if (fund == null) {
        fundPerformanceSimulator.simulateFundPerformanceGrid(
            calculationDate,
            fundPerformanceUsefulCollectionsWrapper,
            fundDtoList,
            fundId,
            fundIndex,
            investorCashflow
        );
      } else {
        fundPerformanceSimulator.simulateFundPerformanceGrid(
            calculationDate,
            fundPerformanceUsefulCollectionsWrapper,
            fundDtoList,
            fund,
            fundIndex,
            deals
        );
      }

    } catch (IllegalStatementException e) {
      logger.error("An error occurred", e);
    }
  }

}
