package com.africinvest.erp.service.impl.Fund;


import com.africinvest.erp.domain.deal.DealProjection;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.fund.PartialCashflow;
import com.africinvest.erp.service.Parameter.IForexService;
import com.africinvest.erp.service.portfolio.IPortfolioPerformanceSimulator;
import java.util.*;
import lombok.Getter;

public class PortfolioDealIndicatorsCalculatorTask implements Runnable {


  Map<String, List<PartialCashflow>> partialCashflowsMap;
  private DealProjection dealProjection;
  private Date calculationDate;
  private int lfcy;
  private IPortfolioPerformanceSimulator portfolioPerformanceSimulator;
  @Getter
  private Map<String, Object> keyDatesAndAmountsMap = new HashMap<>();
  @Getter
  private Map<String, Object> indicatorsMap = new HashMap<>();
  private IForexService forexService;
  private String referenceCurrency;

  private double fxCoeff;

  public PortfolioDealIndicatorsCalculatorTask(DealProjection dealProjection, Date calculationDate, int lfcy,
      IPortfolioPerformanceSimulator portfolioPerformanceSimulator,
      IForexService forexService, String referenceCurrency) {

    this.dealProjection = dealProjection;
    this.calculationDate = calculationDate;
    this.lfcy = lfcy;
    this.portfolioPerformanceSimulator = portfolioPerformanceSimulator;
    this.forexService = forexService;
    this.referenceCurrency = referenceCurrency;
  }

  @Override
  public void run() {

    Set<FundCashflow> cashflows = portfolioPerformanceSimulator.calculateDealPerformanceTotalIndicators(dealProjection, calculationDate,
        lfcy, keyDatesAndAmountsMap,
        indicatorsMap);
    setCoeff();
    convertToGlobalCurrency();
    calculatePartialCashflows(cashflows);
    convertPartialCashflowListToEur(getPartialCashflows(), fxCoeff);
    convertPartialCashflowListToEur(getAllPartialCashflows(), fxCoeff);
    convertPartialCashflowListToEur(getUnrealizedPartialCashflows(), fxCoeff);

  }

  void setCoeff() {
    Map<String, Double> rates = forexService.getRecentRates(calculationDate);
    String currency = (lfcy == 1) ? dealProjection.getFundCurrency()
        : dealProjection.getCurrency();

    double referenceRate = rates.getOrDefault(referenceCurrency, 1.0);
    double sourceCurrRate = rates.getOrDefault(currency, 0.0);
    fxCoeff = Double.valueOf(sourceCurrRate).equals(0.0) ? 1 : (referenceRate / sourceCurrRate);

  }

  void convertToGlobalCurrency() {
    keyDatesAndAmountsMap.put("lastValoDebtAmount", (Double) keyDatesAndAmountsMap.get("lastValoDebtAmount") * fxCoeff);
    keyDatesAndAmountsMap.put("lastValoEquityAmount", (Double) keyDatesAndAmountsMap.get("lastValoEquityAmount") * fxCoeff);

    indicatorsMap.put("investedInEquity", (Double) indicatorsMap.get("investedInEquity") * fxCoeff);
    indicatorsMap.put("investedInDebt", (Double) indicatorsMap.get("investedInDebt") * fxCoeff);
    indicatorsMap.put("investedInEquityCatalog", (Double) indicatorsMap.get("investedInEquityCatalog") * fxCoeff);
    indicatorsMap.put("investedInDebtCatalog", (Double) indicatorsMap.get("investedInDebtCatalog") * fxCoeff);
    indicatorsMap.put("investedInEquityHorsCatalog", (Double) indicatorsMap.get("investedInEquityHorsCatalog") * fxCoeff);
    indicatorsMap.put("investedInDebtHorsCatalog", (Double) indicatorsMap.get("investedInDebtHorsCatalog") * fxCoeff);
    indicatorsMap.put("investedInEquityFree", (Double) indicatorsMap.get("investedInEquityFree") * fxCoeff);
    indicatorsMap.put("investedInDebtFree", (Double) indicatorsMap.get("investedInDebtFree") * fxCoeff);
    indicatorsMap.put("totalDivestedDebtAmount", (Double) indicatorsMap.get("totalDivestedDebtAmount") * fxCoeff);
    indicatorsMap.put("totalInvestedDebtAmount", (Double) indicatorsMap.get("totalInvestedDebtAmount") * fxCoeff);
    indicatorsMap.put("totalDivestedEquityAmount", (Double) indicatorsMap.get("totalDivestedEquityAmount") * fxCoeff);
    indicatorsMap.put("totalInvestedEquityAmount", (Double) indicatorsMap.get("totalInvestedEquityAmount") * fxCoeff);
    indicatorsMap.put("realizedProceeds", (Double) indicatorsMap.get("realizedProceeds") * fxCoeff);
    indicatorsMap.put("totalOfCurrentProceedsDebt", (Double) indicatorsMap.get("totalOfCurrentProceedsDebt") * fxCoeff);
    indicatorsMap.put("totalOfCurrentProceedsEquity", (Double) indicatorsMap.get("totalOfCurrentProceedsEquity") * fxCoeff);
    indicatorsMap.put("totalOfCurrentProceeds", (Double) indicatorsMap.get("totalOfCurrentProceeds") * fxCoeff);
    indicatorsMap.put("realizedCostOfInvestment", (Double) indicatorsMap.get("realizedCostOfInvestment") * fxCoeff);
  }


  void calculatePartialCashflows(Set<FundCashflow> cashflows) {
    Map<String, Object> indicatotrsNeededForPartialCashflows = new HashMap<>();
    indicatotrsNeededForPartialCashflows.put("dateOfLastDivestmentDebt",
        keyDatesAndAmountsMap.get("dateOfLastDivestmentDebt"));
    indicatotrsNeededForPartialCashflows.put("dateOfLastDivestmentEquity",
        keyDatesAndAmountsMap.get("dateOfLastDivestmentEquity"));
    indicatotrsNeededForPartialCashflows.put("dateOfLastValoDebt",
        keyDatesAndAmountsMap.get("dateOfLastValoDebt"));
    indicatotrsNeededForPartialCashflows.put("dateOfLastValoEquity",
        keyDatesAndAmountsMap.get("dateOfLastValoEquity"));
    indicatotrsNeededForPartialCashflows.put("divestedPartDebt", 0f);
    indicatotrsNeededForPartialCashflows.put("divestedPartEquity", 0f);
    indicatotrsNeededForPartialCashflows.put("lastValoEquityAmount",
        keyDatesAndAmountsMap.get("lastValoEquityAmount"));
    indicatotrsNeededForPartialCashflows.put("lastValoDebtAmount",
        keyDatesAndAmountsMap.get("lastValoDebtAmount"));

    partialCashflowsMap = portfolioPerformanceSimulator.preparePartialCashflowsList(cashflows, lfcy, calculationDate,
        indicatotrsNeededForPartialCashflows);

  }

  List<PartialCashflow> getPartialCashflows() {
    return partialCashflowsMap.get("partialCashflows");
  }

  List<PartialCashflow> getUnrealizedPartialCashflows() {
    return partialCashflowsMap.get("unrealizedPartialCashflows");
  }

  List<PartialCashflow> getAllPartialCashflows() {
    return partialCashflowsMap.get("allPartialCashflows");
  }

  private List<PartialCashflow> convertPartialCashflowListToEur(List<PartialCashflow> cfs, double fxCoeff) {
    List<PartialCashflow> resultPcfsList = new ArrayList<>();
    for (PartialCashflow pcf : cfs) {
      resultPcfsList.add(new PartialCashflow(pcf.getDate(), pcf.getAmount() * fxCoeff));
    }
    return resultPcfsList;
  }


}

