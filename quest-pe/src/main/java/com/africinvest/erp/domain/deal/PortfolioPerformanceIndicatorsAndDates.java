package com.africinvest.erp.domain.deal;

import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.DivAndIntCalculationMethodEnum;
import com.africinvest.erp.enumerations.RealizedAmountsCalculationMethodEnum;
import com.africinvest.erp.enumerations.RealizedPercentageCalculationForEquityMethodEnum;
import com.africinvest.utils.DateUtils;
import com.africinvest.utils.formatters.NumericFormatter;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PortfolioPerformanceIndicatorsAndDates {

  private static final boolean SPLIT_LAST_VALO_DIVESTMENT_DATES = true;

  private static final float DIVESTED_MAX_PERCENTAGE = 100.0f;
  public static final float PERCENTAGE_MULTIPLIER = 100f;

  private Date dateOfLastValoDebt;

  private Date dateOfLastValoEquity;

  private double lastValoDebtAmount = 0;

  private double lastValoEquityAmount = 0;

  private double investedInEquity = 0;

  private double investedInDebt = 0;

  private double investedInEquityCatalog = 0;

  private double investedInDebtCatalog = 0;

  private double investedInEquityHorsCatalog = 0;

  private double investedInDebtHorsCatalog = 0;

  private double investedInEquityFree = 0;

  private double investedInDebtFree = 0;

  private long numberOfDivestedShares = 0;

  private double totalDivestedDebtAmount = 0;

  private double totalInvestedDebtAmount = 0;

  private double totalDivestedEquityAmount = 0;

  private double totalInvestedEquityAmount = 0;

  private long numberOfInvestedShares = 0;

  private double realizedProceeds = 0;

  private double totalOfCurrentProceedsDebt = 0;

  private double totalOfCurrentProceedsEquity = 0;

  private double totalOfCurrentProceeds = 0;

  private double totalNumberOfShares = 0;

  private double costOfExited = 0;

  private double costOfExitedDebt = 0;

  private double costOfExitedEquity = 0;

  private float divested = 0;

  private float divestedPartDebt = 0;

  private float divestedPartEquity = 0;

  private double held = 0;

  private double costOfUnrealized = 0;

  private double relalizedDividendsAndInterests = 0;

  private double capitalGain = 0;

  private float costMultiple = 0;

  private double unrealizedDividendsAndInterests = 0;

  private double unrealizedCapitalGain = 0;

  private float unrealizedCostMultiple = 0;

  private float overallCostMultiple = 0;

  private double lastValoAmount = 0;

  private double totalInvested = 0;

  private double overallCapitalGain = 0;

  private double realizedCostOfInvestment = 0;

  public PortfolioPerformanceIndicatorsAndDates(Map<String, Object> keyDatesAndAmountsMap,
      Map<String, Object> indicatorsMap, Date calculationDate) {

    dateOfLastValoDebt = (Date) keyDatesAndAmountsMap.get("dateOfLastValoDebt");
    dateOfLastValoEquity = (Date) keyDatesAndAmountsMap.get("dateOfLastValoEquity");
    lastValoDebtAmount = (Double) keyDatesAndAmountsMap.get("lastValoDebtAmount");
    lastValoEquityAmount = (Double) keyDatesAndAmountsMap.get("lastValoEquityAmount");
    investedInEquity = (Double) indicatorsMap.get("investedInEquity");
    investedInDebt = (Double) indicatorsMap.get("investedInDebt");
    investedInEquityCatalog = (Double) indicatorsMap.get("investedInEquityCatalog");
    investedInDebtCatalog = (Double) indicatorsMap.get("investedInDebtCatalog");
    investedInEquityHorsCatalog = (Double) indicatorsMap.get("investedInEquityHorsCatalog");
    investedInDebtHorsCatalog = (Double) indicatorsMap.get("investedInDebtHorsCatalog");
    investedInEquityFree = (Double) indicatorsMap.get("investedInEquityFree");
    investedInDebtFree = (Double) indicatorsMap.get("investedInDebtFree");
    numberOfDivestedShares = (Long) indicatorsMap.get("numberOfDivestedShares");
    totalDivestedDebtAmount = (Double) indicatorsMap.get("totalDivestedDebtAmount");
    totalInvestedDebtAmount = (Double) indicatorsMap.get("totalInvestedDebtAmount");
    totalDivestedEquityAmount = (Double) indicatorsMap.get("totalDivestedEquityAmount");
    totalInvestedEquityAmount = (Double) indicatorsMap.get("totalInvestedEquityAmount");
    numberOfInvestedShares = (Long) indicatorsMap.get("numberOfInvestedShares");
    realizedProceeds = (Double) indicatorsMap.get("realizedProceeds");
    totalOfCurrentProceedsDebt = (Double) indicatorsMap.get("totalOfCurrentProceedsDebt");
    totalOfCurrentProceedsEquity = (Double) indicatorsMap.get("totalOfCurrentProceedsEquity");
    totalOfCurrentProceeds = (Double) indicatorsMap.get("totalOfCurrentProceeds");
    realizedCostOfInvestment = (Double) indicatorsMap.get("realizedCostOfInvestment");
  }

  public PortfolioPerformanceIndicatorsAndDates(List<Map<String, Object>> keyDatesAndAmountsMapList,
      List<Map<String, Object>> indicatorsMapList) {
    for (Map<String, Object> keyDatesAndAmountsMap : keyDatesAndAmountsMapList) {
      lastValoDebtAmount += (Double) keyDatesAndAmountsMap.get("lastValoDebtAmount");
      lastValoEquityAmount += (Double) keyDatesAndAmountsMap.get("lastValoEquityAmount");
    }
    for (Map<String, Object> indicatorsMap : indicatorsMapList) {
      investedInEquity += (Double) indicatorsMap.get("investedInEquity");
      investedInDebt += (Double) indicatorsMap.get("investedInDebt");
      investedInEquityCatalog += (Double) indicatorsMap.get("investedInEquityCatalog");
      investedInDebtCatalog += (Double) indicatorsMap.get("investedInDebtCatalog");
      investedInEquityHorsCatalog += (Double) indicatorsMap.get("investedInEquityHorsCatalog");
      investedInDebtHorsCatalog += (Double) indicatorsMap.get("investedInDebtHorsCatalog");
      investedInEquityFree += (Double) indicatorsMap.get("investedInEquityFree");
      investedInDebtFree += (Double) indicatorsMap.get("investedInDebtFree");
      numberOfDivestedShares += (Long) indicatorsMap.get("numberOfDivestedShares");
      totalDivestedDebtAmount += (Double) indicatorsMap.get("totalDivestedDebtAmount");
      totalInvestedDebtAmount += (Double) indicatorsMap.get("totalInvestedDebtAmount");
      totalDivestedEquityAmount += (Double) indicatorsMap.get("totalDivestedEquityAmount");
      totalInvestedEquityAmount += (Double) indicatorsMap.get("totalInvestedEquityAmount");
      numberOfInvestedShares += (Long) indicatorsMap.get("numberOfInvestedShares");
      realizedProceeds += (Double) indicatorsMap.get("realizedProceeds");
      totalOfCurrentProceedsDebt += (Double) indicatorsMap.get("totalOfCurrentProceedsDebt");
      totalOfCurrentProceedsEquity += (Double) indicatorsMap.get("totalOfCurrentProceedsEquity");
      totalOfCurrentProceeds += (Double) indicatorsMap.get("totalOfCurrentProceeds");
      realizedCostOfInvestment += (Double) indicatorsMap.get("realizedCostOfInvestment");
    }
  }


  public PortfolioPerformanceSimulation toPortfolioPerformanceSimulation(Deal deal,
      Map<String, Object> indicatorsMap,
      Map<String, Object> datesMap, Map<String, Double> IrrMap) {
    PortfolioPerformanceSimulation performance = new PortfolioPerformanceSimulation();
    setPortfolioPerformanceSimulationDates(deal, datesMap, performance);

    performance.setInvestedInEquity(NumericFormatter.formatAmount(investedInEquity));
    performance.setInvestedInDebt(NumericFormatter.formatAmount(investedInDebt));
    performance.setInvestedInEquityCatalog(NumericFormatter.formatAmount(investedInEquityCatalog));
    performance.setInvestedInDebtCatalog(NumericFormatter.formatAmount(investedInDebtCatalog));
    performance.setInvestedInEquityHorsCatalog(NumericFormatter.formatAmount(investedInEquityHorsCatalog));
    performance.setInvestedInDebtHorsCatalog(NumericFormatter.formatAmount(investedInDebtHorsCatalog));
    performance.setInvestedInEquityFree(NumericFormatter.formatAmount(investedInEquityFree));
    performance.setInvestedInDebtFree(NumericFormatter.formatAmount(investedInDebtFree));
    performance.setTotalInvested(NumericFormatter.formatAmount(totalInvested));
    performance.setCostOfExitedDebt(NumericFormatter.formatAmount(costOfExitedDebt));
    performance.setCostOfExitedEquity(NumericFormatter.formatAmount(costOfExitedEquity));
    performance.setCostOfExited(NumericFormatter.formatAmount(costOfExited));
    performance.setDivested(NumericFormatter.formatRateFloat(divested));
    performance.setRealizedProceeds(NumericFormatter.formatAmount(realizedProceeds));
    performance.setDivestedPartDebt(divestedPartDebt);
    performance.setDivestedPartEquity(divestedPartEquity);
    // performance.setNotDivestedPartDebt(notDivestedPartDebt);
    // performance.setNotDivestedPartEquity(notDivestedPartEquity);
    performance.setHeld(NumericFormatter.formatRateFloat(held));
    performance.setCostOfUnrealized(NumericFormatter.formatAmount(costOfUnrealized));
    performance.setDividendsAndInterests(
        NumericFormatter.formatAmount(relalizedDividendsAndInterests));
    performance.setCapitalGain(NumericFormatter.formatAmount(capitalGain));
    performance.setCostMultiple(NumericFormatter.formatRateFloat(costMultiple));
    performance.setUnrealizedDividendsAndInterests(
        NumericFormatter.formatAmount(unrealizedDividendsAndInterests));
    if (this.divested < DIVESTED_MAX_PERCENTAGE) {
      performance.setFmv(NumericFormatter.formatAmount(lastValoAmount));
    }
    performance.setUnrealizedCapitalGain(NumericFormatter.formatAmount(unrealizedCapitalGain));
    performance.setOverallCapitalGain(NumericFormatter.formatAmount(overallCapitalGain));
    performance.setUnrealizedCostMultiple(NumericFormatter.formatRateFloat(unrealizedCostMultiple));
    performance.setOverallCostMultiple(NumericFormatter.formatRateFloat(overallCostMultiple));
    performance.setGrossIrr(IrrMap.get("grossIrr"));
    if (this.divested < DIVESTED_MAX_PERCENTAGE) {
      performance.setUnrealizedGrossIrr(IrrMap.get("unrealizedGrossIrr"));
    }
    performance.setOverallGrossIrr(IrrMap.get("overallGrossIrr"));
    Parameter valuationMethod = (Parameter) indicatorsMap.get("valuationMethod");
    performance.setValuationMethod(
        (valuationMethod == null) ? null : ParameterMapper.toParameterDto(valuationMethod));
    return performance;

  }

  public void setPortfolioPerformanceSimulationDates(Deal deal, Map<String, Object> datesMap, PortfolioPerformanceSimulation performance) {
    if (deal != null && deal.getInvestmentDate() != null) {
      performance.setFirstInvestmentDate(deal.getInvestmentDate().getTime());
    }

    if (SPLIT_LAST_VALO_DIVESTMENT_DATES) {
      if (datesMap != null) {
        Date dateOfLastValoDebt = (Date) datesMap.get("dateOfLastValoDebt");
        Date dateOfLastValoEquity = (Date) datesMap.get("dateOfLastValoEquity");
        Long dateOfLastValoDebtTS = DateUtils.returnTimeStampIfValidDate(dateOfLastValoDebt);
        Long dateOfLastValoEquityTS = DateUtils.returnTimeStampIfValidDate(dateOfLastValoEquity);
        if (dateOfLastValoDebtTS != null && dateOfLastValoEquityTS != null) {
          performance.setLastDivestmentValoDate(
              Math.max(dateOfLastValoEquityTS, dateOfLastValoDebtTS));
        } else if (dateOfLastValoDebtTS != null) {
          performance.setLastDivestmentValoDate(dateOfLastValoDebtTS);
        } else if (dateOfLastValoEquityTS != null) {
          performance.setLastDivestmentValoDate(dateOfLastValoEquityTS);
        }
      }

      if (datesMap != null) {
        Date dateOfLastDivestmentDebt = (Date) datesMap.get("dateOfLastDivestmentDebt");
        Date dateOfLastDivestmentEquity = (Date) datesMap.get("dateOfLastDivestmentEquity");
        Long dateOfLastDivestmentDebtTS = DateUtils.returnTimeStampIfValidDate(
            dateOfLastDivestmentDebt);
        Long dateOfLastDivestmentEquityTS = DateUtils.returnTimeStampIfValidDate(
            dateOfLastDivestmentEquity);
        if (dateOfLastDivestmentDebtTS != null && dateOfLastDivestmentEquityTS != null) {
          performance
              .setLastDivestmentDate(
                  Math.max(dateOfLastDivestmentDebtTS, dateOfLastDivestmentEquityTS));
        } else if (dateOfLastDivestmentDebtTS != null) {
          performance.setLastDivestmentDate(dateOfLastDivestmentDebtTS);
        } else if (dateOfLastDivestmentEquityTS != null) {
          performance.setLastDivestmentDate(dateOfLastDivestmentEquityTS);
        }
      }
    } else {
      if (deal != null && deal.getExitValoDate() != null) {
        performance.setLastDivestmentValoDate(deal.getExitValoDate().getTime());
      }
    }
  }

  public Map<String, Object> toMap() {
    Map<String, Object> total = new HashMap<>();
    total.put("investedInEquity", NumericFormatter.formatAmount(investedInEquity));
    total.put("investedInDebt", NumericFormatter.formatAmount(investedInDebt));
     total.put("investedInEquityCatalog",NumericFormatter.formatAmount(investedInEquityCatalog));
     total.put("investedInDebtCatalog",NumericFormatter.formatAmount(investedInDebtCatalog));
     total.put("investedInEquityHorsCatalog",NumericFormatter.formatAmount(investedInEquityHorsCatalog));
     total.put("investedInDebtHorsCatalog",NumericFormatter.formatAmount(investedInDebtHorsCatalog));
     total.put("investedInEquityFree",NumericFormatter.formatAmount(investedInEquityFree));
     total.put("investedInDebtFree",NumericFormatter.formatAmount(investedInDebtFree));
    total.put("totalInvested", NumericFormatter.formatAmount(totalInvested));
    total.put("costOfExitedDebt", NumericFormatter.formatAmount(costOfExitedDebt));
    total.put("costOfExitedEquity", NumericFormatter.formatAmount(costOfExitedEquity));
    total.put("costOfExited", NumericFormatter.formatAmount(costOfExited));
    total.put("divested", NumericFormatter.formatRateFloat(divested));
    total.put("realizedProceeds", NumericFormatter.formatAmount(realizedProceeds));
    total.put("divestedPartDebt", divestedPartDebt);
    total.put("divestedPartEquity", divestedPartEquity);
    //total.put("held",NumericFormatter.formatRateFloat(held));
    total.put("costOfUnrealized", NumericFormatter.formatAmount(costOfUnrealized));
    total.put("dividendsAndInterests", NumericFormatter.formatAmount(relalizedDividendsAndInterests));
    total.put("capitalGain", NumericFormatter.formatAmount(capitalGain));
    total.put("costMultiple", NumericFormatter.formatRateFloat(costMultiple));
    total.put("unrealizedDividendsAndInterests", NumericFormatter.formatAmount(unrealizedDividendsAndInterests));
    if (this.divested < DIVESTED_MAX_PERCENTAGE) {
      total.put("fmv", NumericFormatter.formatAmount(lastValoAmount));
    }
    total.put("unrealizedCapitalGain", NumericFormatter.formatAmount(unrealizedCapitalGain));
    total.put("overallCapitalGain", NumericFormatter.formatAmount(overallCapitalGain));
    total.put("unrealizedCostMultiple", NumericFormatter.formatRateFloat(unrealizedCostMultiple));
    total.put("overallCostMultiple", NumericFormatter.formatRateFloat(overallCostMultiple));
    return total;
  }


  public void calculateValues(RealizedPercentageCalculationForEquityMethodEnum realizedPercentageEquityCalculationMethod,
      RealizedAmountsCalculationMethodEnum realizedAmountsCalculationMethod,
      DivAndIntCalculationMethodEnum divAndIntCalculationMethod
  ) {
    // calculate lastValoAmount
    this.setLastValoAmount(this.getLastValoDebtAmount() + this.getLastValoEquityAmount());

    // calculate total invested
    this.setTotalInvested(this.getInvestedInDebt() + this.getInvestedInEquity());

    // calculate divestedPartDebt
    if (this.getTotalDivestedDebtAmount() > 0) {
      this.setDivestedPartDebt((float) (this.getTotalDivestedDebtAmount() / this.getTotalInvestedDebtAmount()));
    }
    // calculate divestedPartEquity
    if (realizedPercentageEquityCalculationMethod.equals(RealizedPercentageCalculationForEquityMethodEnum.AMOUNT)) {
      // calculate divestedPartEquity
      if (this.getTotalDivestedEquityAmount() > 0) {
        this.setDivestedPartEquity((float) (this.getTotalDivestedEquityAmount() / this.getTotalInvestedEquityAmount()));
      }
    } else {
      if (this.getNumberOfInvestedShares() > 0) {
        this.setDivestedPartEquity((float) this.getNumberOfDivestedShares() / this.getNumberOfInvestedShares());
      }
    }

    // calculate costOfExitedInEquity
    this.setCostOfExitedEquity(Math.floor(this.getInvestedInEquity() * this.getDivestedPartEquity()));
    // calculate costOfExitedInDebt
    this.setCostOfExitedDebt(this.getInvestedInDebt() * this.getDivestedPartDebt());
    if (realizedAmountsCalculationMethod.equals(RealizedAmountsCalculationMethodEnum.REALIZED_AMOUNT_IN_CASHFLOW)) {
      // calculate costOfExited
      this.setCostOfExited(Math.floor(this.getRealizedCostOfInvestment()));
    } else {
      // calculate costOfExited
      this.setCostOfExited(Math.floor(this.getCostOfExitedDebt() + this.getCostOfExitedEquity()));
    }

    // calculate costOfUnrealized
    if (this.getDivested() < DIVESTED_MAX_PERCENTAGE) {
      this.setCostOfUnrealized(this.getTotalInvested() - this.getCostOfExited());
    }

    // calculate Divested
    if (this.getTotalInvested() > 0) {
      this.setDivested((float) Math.round((this.getCostOfExited() / this.getTotalInvested()) * PERCENTAGE_MULTIPLIER));
    }
    // calculate realized and unrealized dividends And Interests

    if (divAndIntCalculationMethod.equals(DivAndIntCalculationMethodEnum.SKIP_UNREALIZED_PART)) {
      this.setRelalizedDividendsAndInterests(Math.floor((this.getTotalOfCurrentProceedsDebt() + this.getTotalOfCurrentProceedsEquity())));
      this.setUnrealizedDividendsAndInterests(0d);
    } else {
      this.setRelalizedDividendsAndInterests(Math.floor((this.getTotalOfCurrentProceedsDebt() * this.getDivestedPartDebt()
          + this.getTotalOfCurrentProceedsEquity() * this.getDivestedPartEquity())));
      if (this.getDivested() < DIVESTED_MAX_PERCENTAGE) {
        this.setUnrealizedDividendsAndInterests(Math.round(this.getTotalOfCurrentProceeds() - this.getRelalizedDividendsAndInterests()));
      }
    }

    // calculate capitalGain
    this.setCapitalGain(Math.floor((this.getRealizedProceeds() + this.getRelalizedDividendsAndInterests() - this.getCostOfExited())));

    // calculate costMultiple
    if (Math.abs(this.getCostOfExited()) > 0) {
      this.setCostMultiple(NumericFormatter.formatMultipleFloat(
          ((this.getRealizedProceeds() + this.getRelalizedDividendsAndInterests()) / this.getCostOfExited())));
    }

    // calculate unrealizedCapitalGain
    if (this.getDivested() < DIVESTED_MAX_PERCENTAGE) {
      this.setUnrealizedCapitalGain((float) Math.floor(
          (this.getLastValoAmount() + this.getUnrealizedDividendsAndInterests() - this.getCostOfUnrealized())));
    }

    // calculate unrealizedCostMultiple
    if ((this.getDivested() < DIVESTED_MAX_PERCENTAGE) && (this.getCostOfUnrealized() > 0)) {
      this.setUnrealizedCostMultiple(NumericFormatter.formatMultipleFloat(
          ((this.getLastValoAmount() + this.getUnrealizedDividendsAndInterests()) / this.getCostOfUnrealized())));
    }

    // calculate overallCapitalGain
    this.setOverallCapitalGain(Math.floor(this.getCapitalGain() + this.getUnrealizedCapitalGain()));

    // calculate overallCostMultiple
    if (this.getTotalInvested() > 0) {
      this.setOverallCostMultiple(NumericFormatter.formatMultipleFloat(((this.getOverallCapitalGain() / this.getTotalInvested()) + 1)));
    }

  }


}
