package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.domain.deal.DealProjection;
import com.africinvest.erp.domain.deal.PortfolioPerformanceIndicatorsAndDates;
import com.africinvest.erp.enumerations.DivAndIntCalculationMethodEnum;
import com.africinvest.erp.enumerations.RealizedAmountsCalculationMethodEnum;
import com.africinvest.erp.enumerations.RealizedPercentageCalculationForEquityMethodEnum;
import com.africinvest.erp.service.Parameter.IForexService;
import com.africinvest.erp.service.portfolio.IPortfolioPerformanceSimulator;
import com.africinvest.utils.CalculationUtils;
import java.util.*;
import java.util.stream.Collectors;
import lombok.Getter;

public class PortfolioTotalsCalculatorTask implements Runnable {

  private List<DealProjection> dealProjections;
  private Date calculationDate;
  private int lfcy;
  private IPortfolioPerformanceSimulator portfolioPerformanceSimulator;
  private RealizedPercentageCalculationForEquityMethodEnum realizedPercentageEquityCalculationMethod;
  private RealizedAmountsCalculationMethodEnum realizedAmountsCalculationMethod;
  private DivAndIntCalculationMethodEnum divAndIntCalculationMethod;
  private IForexService forexService;

  @Getter
  private Map<String, Object> totals;

  public PortfolioTotalsCalculatorTask(List<DealProjection> dealProjections, Date calculationDate, int lfcy,
      IPortfolioPerformanceSimulator portfolioPerformanceSimulator,
      RealizedPercentageCalculationForEquityMethodEnum realizedPercentageEquityCalculationMethod,
      RealizedAmountsCalculationMethodEnum realizedAmountsCalculationMethod,
      DivAndIntCalculationMethodEnum divAndIntCalculationMethod,
      IForexService forexService) {
    this.dealProjections = dealProjections;
    this.calculationDate = calculationDate;
    this.lfcy = lfcy;
    this.portfolioPerformanceSimulator = portfolioPerformanceSimulator;
    this.realizedPercentageEquityCalculationMethod = realizedPercentageEquityCalculationMethod;
    this.realizedAmountsCalculationMethod = realizedAmountsCalculationMethod;
    this.divAndIntCalculationMethod = divAndIntCalculationMethod;
    this.forexService = forexService;
  }

  @Override
  public void run() {
    List<PortfolioDealIndicatorsCalculatorTask> tasks = new ArrayList<>();
    List<Thread> threads = new ArrayList<>();

    if (dealProjections.isEmpty()) {
      totals = new HashMap<>();
      return;
    }

    String referenceCurrency = forexService.getReferenceCurrencyName();
    for (DealProjection dealProjection : dealProjections) {
      PortfolioDealIndicatorsCalculatorTask task = new PortfolioDealIndicatorsCalculatorTask(dealProjection, calculationDate, lfcy,
          portfolioPerformanceSimulator, forexService, referenceCurrency);
      Thread thread = new Thread(task);
      threads.add(thread);
      tasks.add(task);
      thread.start();
    }
    for (Thread thread : threads) {
      try {
        thread.join();
      } catch (InterruptedException e) {
        throw new RuntimeException(e);
      }
    }

    Double grossIrr = CalculationUtils.calculateIRR(
        tasks.stream().map(PortfolioDealIndicatorsCalculatorTask::getPartialCashflows).flatMap(Collection::stream).collect(
            Collectors.toList()));
    Double unrealizedGrossIrr = CalculationUtils.calculateIRR(
        tasks.stream().map(PortfolioDealIndicatorsCalculatorTask::getUnrealizedPartialCashflows).flatMap(Collection::stream).collect(
            Collectors.toList()));
    Double overallGrossIrr = CalculationUtils.calculateIRR(
        tasks.stream().map(PortfolioDealIndicatorsCalculatorTask::getAllPartialCashflows).flatMap(Collection::stream).collect(
            Collectors.toList()));

    PortfolioPerformanceIndicatorsAndDates indicatorsMapTotal = new PortfolioPerformanceIndicatorsAndDates(
        tasks.stream().map(PortfolioDealIndicatorsCalculatorTask::getKeyDatesAndAmountsMap).collect(Collectors.toList()),
        tasks.stream().map(PortfolioDealIndicatorsCalculatorTask::getIndicatorsMap).collect(Collectors.toList())
    );
    indicatorsMapTotal.calculateValues(realizedPercentageEquityCalculationMethod, realizedAmountsCalculationMethod,
        divAndIntCalculationMethod);
    totals = indicatorsMapTotal.toMap();
    totals.put("grossIrr", grossIrr);
    totals.put("unrealizedGrossIrr", unrealizedGrossIrr);
    totals.put("overallGrossIrr", overallGrossIrr);

  }


}
