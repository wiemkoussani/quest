package com.africinvest.erp.service.impl.portfolio;

import com.africinvest.erp.converters.mappers.CurrencyMapper;
import com.africinvest.erp.converters.mappers.PortfolioMapper;
import com.africinvest.erp.domain.deal.*;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.fund.PartialCashflow;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.questConfig.CalculationKey;
import com.africinvest.erp.domain.questConfig.CalculationMode;
import com.africinvest.erp.dto.deal.PortfolioPerformanceSimulationHistoryDto;
import com.africinvest.erp.dto.fund.CompanyValuationParameters;
import com.africinvest.erp.dto.fund.PortfolioPerformanceSimulationIRR;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.exception.custom.RequiredFieldMissingException;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.PortfolioHistoryRepository;
import com.africinvest.erp.repository.deal.PortfolioPerformanceSimulationHistoryRepository;
import com.africinvest.erp.repository.fund.FundCashflowRepository;
import com.africinvest.erp.service.Company.ICompanyShareholdingService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import com.africinvest.erp.service.Reporting.ReportingMapInitService;
import com.africinvest.erp.service.portfolio.IPortfolioPerformanceSimulator;
import com.africinvest.erp.service.questConfig.IQuestConfigService;
import com.africinvest.utils.CalculationUtils;
import com.africinvest.utils.comparators.PartialCashflowComparator;
import com.africinvest.utils.formatters.NumericFormatter;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PortfolioPerformanceSimulatorImpl implements IPortfolioPerformanceSimulator {

  private final FundCashflowRepository fundCashflowRepo;
  private final DealRepository dealRepository;
  private final ICompanyShareholdingService shareholdingService;
  private final ReportingMapInitService reportingMapInitService;
  private final PortfolioHistoryRepository portfolioHistoryRepository;
  private final PortfolioPerformanceSimulationHistoryRepository portfolioPerformanceSimulationHistoryRepository;
  private final PortfolioMapper portfolioMapper;
  private final CurrencyMapper currencyMapper;
  private final IParameterTypesService parameterTypesService;
  private final IQuestConfigService questConfigService;
  private final CalculationKey calculationKey = CalculationKey.SHAREHOLDERS_MODE;

  @Value("${application.shareholdingCalculationMethod}")
  private ShareholdingCalculationMethodEnum shareholdingCalculationMethod;
  @Value("${application.realizedPercentageEquityCalculationMethod}")
  private RealizedPercentageCalculationForEquityMethodEnum realizedPercentageEquityCalculationMethod;
  @Value("${application.realizedAmountsCalculationMethod}")
  private RealizedAmountsCalculationMethodEnum realizedAmountsCalculationMethod;
  @Value("${application.divAndIntCalculationMethod}")
  private DivAndIntCalculationMethodEnum divAndIntCalculationMethod;
  @Value("${application.useDivestedCoeffInPartialCashflowCalculation}")
  private boolean useDivestedCoeffInPartialCashflowCalculation = false;

  public static final float MAX_THRESHOLD = 100f;
  public static final float PERCENT_CONVERSION_FACTOR = 100f;


  @Override
  @Transactional
  /*** to be run **/
  public PortfolioPerformanceSimulationIRR simulatePortfolioPerformance(Deal deal,
      Date calculationDate, int lfcy,
      DataFetchModeEnum fetchMode){
    PortfolioPerformanceSimulationIRR simulation = calculateDealPerformanceIndicators(deal,
        calculationDate, lfcy,
        fetchMode);
    if ((lfcy == 1) && deal.getFirstInvestment().getInvestmentEntity() == null) {
      throw new RequiredFieldMissingException("Investment entity is required for this operation");
    }
    simulation.setCurrency(
        (lfcy == 1) ? deal.getFirstInvestment().getInvestmentEntity().getCurrency()
            : deal.getCurrency());
    return simulation;

  }

  @Override
  @Transactional
  /*** to be run **/
  public PortfolioPerformanceSimulationHistoryDto simulatePortfolioPerformanceHistory(Long dealId,
      Date calculationDate) throws IllegalStatementException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    return portfolioMapper.portfolioPerformanceSimulationToPortfolioPerformanceSimulationHistoryDto(
        simulatePortfolioPerformance(deal, calculationDate, 1,
            DataFetchModeEnum.DB).getPortfolioPerformance());
  }

  @Transactional
  @Override
  public Set<FundCashflow> calculateDealPerformanceTotalIndicators(DealProjection deal,
      Date calculationDate,
      int lfcy, Map<String, Object> keyDatesAndAmountsMap, Map<String, Object> indicatorsMap) {

    Set<FundCashflow> cashflows = calculationDate != null
        ? fundCashflowRepo.findByFundIdAndCompanyIdAndDateLessThanEqual(deal.getFundId(),
        deal.getCompanyId(),
        calculationDate)
        : reportingMapInitService.getFundCashflowsMap().get(deal.getId());

    if (cashflows == null) {
      cashflows = Collections.<FundCashflow>emptySet();
    }
    getkeyDatesAndAmounts(cashflows, calculationDate, lfcy, keyDatesAndAmountsMap);
    Date dateOfLastDivestmentDebt = (Date) keyDatesAndAmountsMap.get("dateOfLastDivestmentDebt");
    calculateIndicators(cashflows, lfcy, dateOfLastDivestmentDebt, indicatorsMap);
    return cashflows;
  }


  @Override
  @Transactional
  public PortfolioPerformanceSimulationIRR calculateDealPerformanceIndicators(Deal deal,
      Date calculationDate,
      int lfcy, DataFetchModeEnum fetchMode){
    if (deal.getFirstInvestment().getInvestmentEntity() == null) {
      throw new RequiredFieldMissingException("Investment entity is required for this operation");
    }
    Fund fund = deal.getFirstInvestment().getInvestmentEntity();
    PortfolioPerformanceSimulationIRR simulation = new PortfolioPerformanceSimulationIRR();
    PortfolioHistory portfolioHistory = portfolioHistoryRepository.findByDealId(deal.getId())
        .orElse(null);
    Set<FundCashflow> cashflows = fetchMode.equals(DataFetchModeEnum.DB) && calculationDate != null
        ? fundCashflowRepo.findByFundIdAndCompanyIdAndDateLessThanEqual(fund.getId(),
        deal.getCompany().getId(),
        calculationDate)
        : reportingMapInitService.getFundCashflowsMap().get(deal.getId());
    Map<String, Object> keyDatesAndAmountsMap = cashflows == null
        ? getkeyDatesAndAmounts(Collections.<FundCashflow>emptySet(), calculationDate, lfcy)
        : getkeyDatesAndAmounts(cashflows, calculationDate, lfcy);
    Date dateOfLastDivestmentDebt = (Date) keyDatesAndAmountsMap.get("dateOfLastDivestmentDebt");
    Date dateOfLastDivestmentEquity = (Date) keyDatesAndAmountsMap.get(
        "dateOfLastDivestmentEquity");
    Map<String, Object> indicatorsMap =
        cashflows == null ? calculateIndicators(Collections.<FundCashflow>emptySet(), calculationDate, lfcy, dateOfLastDivestmentDebt,
            dateOfLastDivestmentEquity)
            : calculateIndicators(cashflows, calculationDate, lfcy, dateOfLastDivestmentDebt, dateOfLastDivestmentEquity);
    PortfolioPerformanceIndicatorsAndDates indicatorsAndDatesWrapper = new PortfolioPerformanceIndicatorsAndDates(keyDatesAndAmountsMap,
        indicatorsMap, calculationDate);

    Long fundId = deal.getFirstInvestment().getInvestmentEntity().getId();
    Long companyId = deal.getCompany().getId();
    Map<String, Object> indicatotrsNeededForPartialCashflows = getIndicatotrsNeededForPartialCashflowsMap(keyDatesAndAmountsMap,
        indicatorsAndDatesWrapper);
    Map<String, List<PartialCashflow>> partialCashflowsMap = cashflows == null
        ? preparePartialCashflowsList(new ArrayList<>(), lfcy, calculationDate, indicatotrsNeededForPartialCashflows)
        : preparePartialCashflowsList(cashflows, lfcy, calculationDate, indicatotrsNeededForPartialCashflows);
    simulation.setAllPartialCashflows(partialCashflowsMap.get("allPartialCashflows"));
    simulation.setPartialCashflows(partialCashflowsMap.get("partialCashflows"));
    simulation.setUnrealizedPartialCashflows(partialCashflowsMap.get("unrealizedPartialCashflows"));
    if (portfolioHistory != null && calculationDate != null && portfolioHistory.isForcedIndicators()) {
      PortfolioPerformanceSimulationHistory history = portfolioPerformanceSimulationHistoryRepository
          .findFirstByPortfolioHistoryIdAndCalculationDateIsLessThanEqualOrderByCalculationDateDesc(
              portfolioHistory.getId(), calculationDate);

      if (history != null) {
        simulation.setPortfolioPerformance(
            portfolioMapper.portfolioPerformanceSimulationHistoryToPortfolioPerformanceSimulation(
                history));
      }
    } else {
      if (fund.getCurrency() != null) {
        simulation.getPortfolioPerformance().setFundCurrency(
            currencyMapper.currencyToCurrencyDto(fund.getCurrency()));
      }

      // calculate lastValoAmount
      updateIndicatorsAndDatesWrapper(deal, calculationDate, fetchMode, indicatorsAndDatesWrapper, companyId, fundId);

      Map<String, Double> IrrMap = calculateIRRIndicators(partialCashflowsMap);

      simulation.setPortfolioPerformance(
          indicatorsAndDatesWrapper.toPortfolioPerformanceSimulation(deal, indicatorsMap, indicatotrsNeededForPartialCashflows, IrrMap));
    }

    if (fund.getCurrency() != null) {
      simulation.getPortfolioPerformance().setFundCurrency(
          currencyMapper.currencyToCurrencyDto(fund.getCurrency()));
    }
    return simulation;
  }

  public void updateIndicatorsAndDatesWrapper(Deal deal, Date calculationDate, DataFetchModeEnum fetchMode,
      PortfolioPerformanceIndicatorsAndDates indicatorsAndDatesWrapper, Long companyId, Long fundId) {
    indicatorsAndDatesWrapper.setLastValoAmount(
        indicatorsAndDatesWrapper.getLastValoDebtAmount() + indicatorsAndDatesWrapper.getLastValoEquityAmount());

    // calculate total invested
    indicatorsAndDatesWrapper.setTotalInvested(
        indicatorsAndDatesWrapper.getInvestedInDebt() + indicatorsAndDatesWrapper.getInvestedInEquity());

    // calculate divestedPartDebt
    if (indicatorsAndDatesWrapper.getTotalDivestedDebtAmount() > 0) {
      indicatorsAndDatesWrapper.setDivestedPartDebt(
          (float) (indicatorsAndDatesWrapper.getTotalDivestedDebtAmount() / indicatorsAndDatesWrapper.getTotalInvestedDebtAmount()));
    }
    // calculate divestedPartEquity
    if (realizedPercentageEquityCalculationMethod.equals(RealizedPercentageCalculationForEquityMethodEnum.AMOUNT)) {
      // calculate divestedPartEquity
      if (indicatorsAndDatesWrapper.getTotalDivestedEquityAmount() > 0) {
        indicatorsAndDatesWrapper.setDivestedPartEquity(
            (float) (indicatorsAndDatesWrapper.getTotalDivestedEquityAmount() / indicatorsAndDatesWrapper.getTotalInvestedEquityAmount()));
      }
    } else {
      if (indicatorsAndDatesWrapper.getNumberOfInvestedShares() > 0) {
        indicatorsAndDatesWrapper.setDivestedPartEquity(
            (float) indicatorsAndDatesWrapper.getNumberOfDivestedShares() / indicatorsAndDatesWrapper.getNumberOfInvestedShares());
      }
    }

    // calculate costOfExitedInEquity
    indicatorsAndDatesWrapper.setCostOfExitedEquity(
        Math.floor(indicatorsAndDatesWrapper.getInvestedInEquity() * indicatorsAndDatesWrapper.getDivestedPartEquity()));
    // calculate costOfExitedInDebt
    indicatorsAndDatesWrapper.setCostOfExitedDebt(
        indicatorsAndDatesWrapper.getInvestedInDebt() * indicatorsAndDatesWrapper.getDivestedPartDebt());
    if (realizedAmountsCalculationMethod.equals(
        RealizedAmountsCalculationMethodEnum.REALIZED_AMOUNT_IN_CASHFLOW)) {
      // calculate costOfExited
      indicatorsAndDatesWrapper.setCostOfExited(Math.floor(indicatorsAndDatesWrapper.getRealizedCostOfInvestment()));
    } else {
      // calculate costOfExited
      indicatorsAndDatesWrapper.setCostOfExited(
          Math.floor(indicatorsAndDatesWrapper.getCostOfExitedDebt() + indicatorsAndDatesWrapper.getCostOfExitedEquity()));
    }

    // calculate costOfUnrealized
    if (indicatorsAndDatesWrapper.getDivested() < MAX_THRESHOLD) {
      indicatorsAndDatesWrapper.setCostOfUnrealized(
          indicatorsAndDatesWrapper.getTotalInvested() - indicatorsAndDatesWrapper.getCostOfExited());
    }

    // calculate Divested
    if (indicatorsAndDatesWrapper.getTotalInvested() > 0) {
      indicatorsAndDatesWrapper.setDivested(
          (float) Math.round(
              (indicatorsAndDatesWrapper.getCostOfExited() / indicatorsAndDatesWrapper.getTotalInvested()) * PERCENT_CONVERSION_FACTOR));
    }

    // calculate Held
    indicatorsAndDatesWrapper.setHeld(getHeld(deal, calculationDate, fetchMode, companyId, fundId));
    // calculate realized and unrealized dividends And Interests
    setRealisedAndUnrealizedDividendsAndInterests(indicatorsAndDatesWrapper);

    // calculate capitalGain
    indicatorsAndDatesWrapper.setCapitalGain(Math.floor(
        (indicatorsAndDatesWrapper.getRealizedProceeds() + indicatorsAndDatesWrapper.getRelalizedDividendsAndInterests()
            - indicatorsAndDatesWrapper.getCostOfExited())));

    // calculate costMultiple
    if (Math.abs(indicatorsAndDatesWrapper.getCostOfExited()) > 0) {
      indicatorsAndDatesWrapper.setCostMultiple(NumericFormatter.formatMultipleFloat(
          ((indicatorsAndDatesWrapper.getRealizedProceeds() + indicatorsAndDatesWrapper.getRelalizedDividendsAndInterests())
              / indicatorsAndDatesWrapper.getCostOfExited())));
    }

    // calculate unrealizedCapitalGain
    if (indicatorsAndDatesWrapper.getDivested() < MAX_THRESHOLD) {
      indicatorsAndDatesWrapper.setUnrealizedCapitalGain((float) Math.floor(
          (indicatorsAndDatesWrapper.getLastValoAmount() + indicatorsAndDatesWrapper.getUnrealizedDividendsAndInterests()
              - indicatorsAndDatesWrapper.getCostOfUnrealized())));
    }

    // calculate unrealizedCostMultiple
    if ((indicatorsAndDatesWrapper.getDivested() < MAX_THRESHOLD) && (
        indicatorsAndDatesWrapper.getCostOfUnrealized() > 0)) {
      indicatorsAndDatesWrapper.setUnrealizedCostMultiple(NumericFormatter.formatMultipleFloat(
          ((indicatorsAndDatesWrapper.getLastValoAmount() + indicatorsAndDatesWrapper.getUnrealizedDividendsAndInterests())
              / indicatorsAndDatesWrapper.getCostOfUnrealized())));
    }

    // calculate overallCapitalGain
    indicatorsAndDatesWrapper.setOverallCapitalGain(Math.floor(
        indicatorsAndDatesWrapper.getCapitalGain()
            + indicatorsAndDatesWrapper.getUnrealizedCapitalGain()));

    // calculate overallCostMultiple
    if (indicatorsAndDatesWrapper.getTotalInvested() > 0) {
      indicatorsAndDatesWrapper.setOverallCostMultiple(NumericFormatter.formatMultipleFloat(
          ((indicatorsAndDatesWrapper.getOverallCapitalGain() / indicatorsAndDatesWrapper.getTotalInvested()) + 1)));
    }
  }

  public void setRealisedAndUnrealizedDividendsAndInterests(PortfolioPerformanceIndicatorsAndDates indicatorsAndDatesWrapper) {
    if (divAndIntCalculationMethod.equals(DivAndIntCalculationMethodEnum.SKIP_UNREALIZED_PART)) {
      indicatorsAndDatesWrapper
          .setRelalizedDividendsAndInterests(
              Math.floor((indicatorsAndDatesWrapper.getTotalOfCurrentProceedsDebt()
                  + indicatorsAndDatesWrapper.getTotalOfCurrentProceedsEquity())));
      indicatorsAndDatesWrapper.setUnrealizedDividendsAndInterests(0d);
    } else {
      indicatorsAndDatesWrapper
          .setRelalizedDividendsAndInterests(
              Math.floor((indicatorsAndDatesWrapper.getTotalOfCurrentProceedsDebt()
                  * indicatorsAndDatesWrapper.getDivestedPartDebt()
                  + indicatorsAndDatesWrapper.getTotalOfCurrentProceedsEquity()
                  * indicatorsAndDatesWrapper.getDivestedPartEquity())));
      if (indicatorsAndDatesWrapper.getDivested() < MAX_THRESHOLD) {
        indicatorsAndDatesWrapper
            .setUnrealizedDividendsAndInterests(
                Math.round(indicatorsAndDatesWrapper.getTotalOfCurrentProceeds()
                    - indicatorsAndDatesWrapper.getRelalizedDividendsAndInterests()));
      }
    }
  }

  private double getHeld(Deal deal, Date calculationDate, DataFetchModeEnum fetchMode, Long companyId, Long fundId) {
    Double held = 0d;
    if (questConfigService.isApplicableValue(calculationKey, CalculationMode.CAP_TABLES)) {
      if (!deal.getHeldHistories().isEmpty()) {
        held = deal.getHeldHistories().stream()
            .max(Comparator.comparing(heldHistory -> heldHistory.getHeldDate().toEpochDay()))
            .get().getHeld();
      }
      held = held != null ? held : 0d;
      return (held);
    } else if (questConfigService.isApplicableValue(calculationKey, CalculationMode.SHAREHOLDING)) {
      Long totalNumberOfSharesOfCompany = shareholdingService.getTotalNumberOfSharesByCompany(
          companyId,
          calculationDate, fetchMode);
      Long totalNumberOfSharesHoldByFund = shareholdingService.getNumberOfSharesByComanyAndShareholder(
          companyId,
          fundId, calculationDate, fetchMode);
      if (totalNumberOfSharesOfCompany > 0) {
        held = (double) totalNumberOfSharesHoldByFund / totalNumberOfSharesOfCompany;
      }
      return (NumericFormatter.formatRateFloat((held * PERCENT_CONVERSION_FACTOR)));
    }
    return (held);
  }

  public Map<String, Object> getIndicatotrsNeededForPartialCashflowsMap(Map<String, Object> keyDatesAndAmountsMap,
      PortfolioPerformanceIndicatorsAndDates indicatorsAndDatesWrapper) {
    Map<String, Object> indicatotrsNeededForPartialCashflows = new HashMap<>();
    indicatotrsNeededForPartialCashflows.put("dateOfLastDivestmentDebt",
        keyDatesAndAmountsMap.get("dateOfLastDivestmentDebt"));
    indicatotrsNeededForPartialCashflows.put("dateOfLastDivestmentEquity",
        keyDatesAndAmountsMap.get("dateOfLastDivestmentEquity"));
    indicatotrsNeededForPartialCashflows.put("dateOfLastValoDebt",
        keyDatesAndAmountsMap.get("dateOfLastValoDebt"));
    indicatotrsNeededForPartialCashflows.put("dateOfLastValoEquity",
        keyDatesAndAmountsMap.get("dateOfLastValoEquity"));
    indicatotrsNeededForPartialCashflows.put("divestedPartDebt",
        indicatorsAndDatesWrapper.getDivestedPartDebt());
    indicatotrsNeededForPartialCashflows.put("divestedPartEquity",
        indicatorsAndDatesWrapper.getDivestedPartEquity());
    indicatotrsNeededForPartialCashflows.put("lastValoEquityAmount",
        indicatorsAndDatesWrapper.getLastValoEquityAmount());
    indicatotrsNeededForPartialCashflows.put("lastValoDebtAmount",
        indicatorsAndDatesWrapper.getLastValoDebtAmount());
    return indicatotrsNeededForPartialCashflows;
  }

  public void getkeyDatesAndAmounts(Set<FundCashflow> cashflows,
      Date calculationDate, int lfcy, Map<String, Object> map) {

    Date dateOfLastValoDebt = new Date(Long.MIN_VALUE);
    double lastValoDebtAmount = 0;
    Date dateOfLastValoEquity = new Date(Long.MIN_VALUE);
    double lastValoEquityAmount = 0;
    Date dateOfLastDivestmentDebt = new Date(Long.MIN_VALUE);
    Date dateOfLastDivestmentEquity = new Date(Long.MIN_VALUE);

    for (FundCashflow cashflow : cashflows) {
      if (cashflow.isInstrumentEqualsTo(CashflowInstrumentEnum.DEBT)) {
        // calculate dateOfLastDivestmentDebt
        if (cashflow.isTypeEqualsTo(CashflowTypeEnum.DIVESTMENT)
            && cashflow.isDateGreaterThan(dateOfLastDivestmentDebt)) {
          dateOfLastDivestmentDebt = cashflow.getDate();
          // calculate dateOfLastValoDebt
        } else if (cashflow.isDateGreaterThan(dateOfLastValoDebt)
            && cashflow.isTypeEqualsTo(CashflowTypeEnum.VALUATION)) {
          dateOfLastValoDebt = cashflow.getDate();
          lastValoDebtAmount = cashflow.getSignedOverallAmount(lfcy);
        }

      } else if (cashflow.isInstrumentEqualsTo(CashflowInstrumentEnum.EQUITY)) {
        // calculate dateOfLastDivestmentEquity
        if (cashflow.isDateGreaterThan(dateOfLastDivestmentEquity)
            && cashflow.isTypeEqualsTo(CashflowTypeEnum.DIVESTMENT)) {
          dateOfLastDivestmentEquity = cashflow.getDate();
          // calculate dateOfLastValoEquity
        } else if (cashflow.isDateGreaterThan(dateOfLastValoEquity)
            && cashflow.isTypeEqualsTo(CashflowTypeEnum.VALUATION)) {
          dateOfLastValoEquity = cashflow.getDate();
          lastValoEquityAmount = cashflow.getSignedOverallAmount(lfcy);
        }
      }
    }
    // }
    map.put("dateOfLastValoDebt", dateOfLastValoDebt);
    map.put("lastValoDebtAmount", lastValoDebtAmount);
    map.put("dateOfLastValoEquity", dateOfLastValoEquity);
    map.put("lastValoEquityAmount", lastValoEquityAmount);
    map.put("dateOfLastDivestmentDebt", dateOfLastDivestmentDebt);
    map.put("dateOfLastDivestmentEquity", dateOfLastDivestmentEquity);
  }

  public Map<String, Object> getkeyDatesAndAmounts(Set<FundCashflow> cashflows,
      Date calculationDate, int lfcy) {
    HashMap<String, Object> map = new HashMap<>();
    getkeyDatesAndAmounts(cashflows, calculationDate, lfcy, map);
    return map;
  }

  public void calculateIndicators(Set<FundCashflow> cashflows, int lfcy, Date dateOfLastDivestmentDebt, Map<String, Object> map) {
    Date lastValuationDate = new Date(Long.MIN_VALUE);
    Parameter valuationMethod = null;
    long numberOfDivestedShares = 0;
    long numberOfInvestedShares = 0;
    double totalDivestedDebtAmount = 0;
    double totalInvestedDebtAmount = 0;
    double totalDivestedEquityAmount = 0;
    double totalInvestedEquityAmount = 0;
    double totalOfCurrentProceedsDebt = 0;
    double totalOfCurrentProceedsEquity = 0;
    double investedInEquity = 0;
    double investedInEquityCatalog = 0;
    double investedInEquityHorsCatalog = 0;
    double investedInEquityFree = 0;
    double investedInDebt = 0;
    double investedInDebtCatalog = 0;
    double investedInDebtHorsCatalog = 0;
    double investedInDebtFree = 0;
    double totalOfCurrentProceeds = 0;
    double realizedProceeds = 0;
    double sumOfCfRealizedAmount = 0;

    for (FundCashflow cashflow : cashflows) {
      if (cashflow.isTypeEqualsTo(CashflowTypeEnum.VALUATION)) {

        if (cashflow.isDateGreaterThan(lastValuationDate)) {
          // Set valuation method
          lastValuationDate = cashflow.getDate();
          valuationMethod = cashflow.getValuationMethod();
        }

      } else if (cashflow.isTypeEqualsTo(CashflowTypeEnum.INVESTMENT)) {
        if (cashflow.isInstrumentEqualsTo(CashflowInstrumentEnum.EQUITY)) {
          // calculate Invested in equity
          investedInEquity += cashflow.getSignedOverallAmount(lfcy);
          if(cashflow.getInvestmentScope()!=null && InvestmentScopeEnum.CATALOGUE.equals(cashflow.getInvestmentScope()))
          {
            investedInEquityCatalog += cashflow.getSignedOverallAmount(lfcy);

          }
          else if(cashflow.getInvestmentScope()!=null && InvestmentScopeEnum.HORS_CATALOGUE.equals(cashflow.getInvestmentScope()))
          {
            investedInEquityHorsCatalog += cashflow.getSignedOverallAmount(lfcy);

          }
          else if(cashflow.getInvestmentScope()!=null && InvestmentScopeEnum.LIBRE.equals(cashflow.getInvestmentScope()))
          {
            investedInEquityFree += cashflow.getSignedOverallAmount(lfcy);

          }
          // calculate number Of invested shares
          numberOfInvestedShares += cashflow.getSignedNumberOfShares();
          // calculate totalInvestedEquityAmount
          totalInvestedEquityAmount += cashflow.getSignedOverallAmount(lfcy);
        } else if (cashflow.isInstrumentEqualsTo(CashflowInstrumentEnum.DEBT)) {
          // calculate Invested in debt
          investedInDebt += cashflow.getSignedOverallAmount(lfcy);
          if(cashflow.getInvestmentScope()!=null && InvestmentScopeEnum.CATALOGUE.equals(cashflow.getInvestmentScope()))
          {
            investedInDebtCatalog += cashflow.getSignedOverallAmount(lfcy);

          }
          else if(cashflow.getInvestmentScope()!=null && InvestmentScopeEnum.HORS_CATALOGUE.equals(cashflow.getInvestmentScope()))
          {
            investedInDebtHorsCatalog += cashflow.getSignedOverallAmount(lfcy);

          }
          else if(cashflow.getInvestmentScope()!=null && InvestmentScopeEnum.LIBRE.equals(cashflow.getInvestmentScope()))
          {
            investedInDebtFree += cashflow.getSignedOverallAmount(lfcy);

          }
          // calculate totalInvestedDebtAmount
          totalInvestedDebtAmount += cashflow.getSignedOverallAmount(lfcy);
        }
        sumOfCfRealizedAmount += cashflow.getSignedRealizedAmount(lfcy);
      } else if (cashflow.isTypeEqualsTo(CashflowTypeEnum.DIVESTMENT)) {
        if (cashflow.isInstrumentEqualsTo(CashflowInstrumentEnum.EQUITY)) {
          // calculate number Of divested shares
          numberOfDivestedShares += cashflow.getNumberOfShares();
          // calculate totalDivestedEquityAmount
          totalDivestedEquityAmount = +cashflow.getSignedOverallAmount(lfcy);
        } else if (cashflow.isInstrumentEqualsTo(CashflowInstrumentEnum.DEBT)) {
          // calculate totalInvestedDebtAmount
          totalDivestedDebtAmount += cashflow.getSignedOverallAmount(lfcy);
        }
        // calculate realizedProceeds
        realizedProceeds += cashflow.getSignedOverallAmount(lfcy);

      } else if (cashflow.isTypeEqualsTo(CashflowTypeEnum.CURRENT_PROCEEDS)) {
        if (cashflow.isInstrumentEqualsTo(CashflowInstrumentEnum.EQUITY)) {
          // calculate totalOfCurrentProceedsEquity (with date inf to last
          // divestment)
          totalOfCurrentProceedsEquity += cashflow.getSignedOverallAmount(lfcy);

        } else if (cashflow.isInstrumentEqualsTo(CashflowInstrumentEnum.DEBT)
            && cashflow.isDateBeforeOrEqualsTo(dateOfLastDivestmentDebt)) {
          // calculate totalOfCurrentProceedsDebt (with date inf to last
          // divestment)
          totalOfCurrentProceedsDebt += cashflow.getSignedOverallAmount(lfcy);
        }
        // calculate totalOfCurrentProceeds
        totalOfCurrentProceeds += cashflow.getSignedOverallAmount(lfcy);

      }
    }
    map.put("valuationMethod", valuationMethod);
    map.put("numberOfDivestedShares", numberOfDivestedShares);
    map.put("numberOfInvestedShares", numberOfInvestedShares * -1);
    map.put("totalDivestedDebtAmount", totalDivestedDebtAmount);
    map.put("totalInvestedDebtAmount", Math.floor(totalInvestedDebtAmount * -1));
    map.put("totalDivestedEquityAmount", totalDivestedEquityAmount);
    map.put("totalInvestedEquityAmount", Math.floor(totalInvestedEquityAmount * -1));
    map.put("totalOfCurrentProceedsDebt", totalOfCurrentProceedsDebt);
    map.put("totalOfCurrentProceedsEquity", totalOfCurrentProceedsEquity);
    map.put("investedInEquity", Math.floor(investedInEquity * -1));
    map.put("investedInDebt", Math.floor(investedInDebt * -1));
    map.put("investedInEquityCatalog", Math.floor(investedInEquityCatalog * -1));
    map.put("investedInDebtCatalog", Math.floor(investedInDebtCatalog * -1));
    map.put("investedInEquityHorsCatalog", Math.floor(investedInEquityHorsCatalog * -1));
    map.put("investedInDebtHorsCatalog", Math.floor(investedInDebtHorsCatalog * -1));
    map.put("investedInEquityFree", Math.floor(investedInEquityFree * -1));
    map.put("investedInDebtFree", Math.floor(investedInDebtFree * -1));
    map.put("totalOfCurrentProceeds", totalOfCurrentProceeds);
    map.put("realizedProceeds", realizedProceeds);
    map.put("realizedCostOfInvestment", Math.floor(sumOfCfRealizedAmount * -1));
  }


  public Map<String, Object> calculateIndicators(Set<FundCashflow> cashflows, Date calculationDate,
      int lfcy,
      Date dateOfLastDivestmentDebt, Date dateOfLastDivestmentEquity) {
    Map<String, Object> indicatorsMap = new HashMap<>();
    calculateIndicators(cashflows, lfcy, dateOfLastDivestmentDebt, indicatorsMap);
    return indicatorsMap;
  }

  @Override
  public Map<String, List<PartialCashflow>> preparePartialCashflowsList(
      Collection<FundCashflow> cashflows, int lfcy,
      Date calculationDate, Map<String, Object> indicatotrsNeededForPartialCashflows) {

    List<PartialCashflow> realizedPartialCashflows = new ArrayList<>();
    List<PartialCashflow> unrealizedPartialCashflows = new ArrayList<>();
    List<PartialCashflow> allPartialCashflows = new ArrayList<>();
    Date dateOfLastDivestmentDebt = (Date) indicatotrsNeededForPartialCashflows.get("dateOfLastDivestmentDebt");
    Date dateOfLastDivestmentEquity = (Date) indicatotrsNeededForPartialCashflows.get("dateOfLastDivestmentEquity");
    Date dateOfLastValoDebt = (Date) indicatotrsNeededForPartialCashflows.get("dateOfLastValoDebt");
    Date dateOfLastValoEquity = (Date) indicatotrsNeededForPartialCashflows.get("dateOfLastValoEquity");
    float divestedPartDebt = (Float) indicatotrsNeededForPartialCashflows.get("divestedPartDebt");
    float divestedPartEquity = (Float) indicatotrsNeededForPartialCashflows.get("divestedPartEquity");
    double lastValoDebtAmount = (Double) indicatotrsNeededForPartialCashflows.get("lastValoDebtAmount");
    double lastValoEquityAmount = (Double) indicatotrsNeededForPartialCashflows.get("lastValoEquityAmount");
    float notDivestedPartDebt = 1 - divestedPartDebt;
    float notDivestedPartEquity = 1 - divestedPartEquity;
    /**
     * --------------------------------------------------------------------------------------------------------
     * Begin of Loop 3: Prepare the list of partial cashflows
     * ---------------------------------------------------------------------------------------------------------
     */
    for (FundCashflow cashflow : cashflows) {
      // prepare List Of Partial Cashflows
      if (!cashflow.isTypeEqualsTo(CashflowTypeEnum.VALUATION)) {
        allPartialCashflows.add(new PartialCashflow(cashflow.getDate(), cashflow.getSignedOverallAmount(lfcy)));
        if (cashflow.isTypeEqualsTo(CashflowTypeEnum.DIVESTMENT) && cashflow.isDateBeforeOrEqualsTo(calculationDate)) {
          realizedPartialCashflows.add(new PartialCashflow(cashflow.getDate(), cashflow.getSignedOverallAmount(lfcy)));
        } else {
          if (cashflow.isInstrumentEqualsTo(CashflowInstrumentEnum.EQUITY)) {
            if (cashflow.isDateBeforeOrEqualsTo(dateOfLastDivestmentEquity)) {
              realizedPartialCashflows.add(new PartialCashflow(cashflow.getDate(),
                  Math.floor(cashflow.getSignedRealizedAmount(lfcy, useDivestedCoeffInPartialCashflowCalculation, divestedPartEquity))));
            }
            if (cashflow.isDateBeforeOrEqualsTo(dateOfLastValoEquity)) {
              if (cashflow.isTypeEqualsTo(CashflowTypeEnum.CURRENT_PROCEEDS) && (cashflow.isDateGreaterThan(dateOfLastDivestmentEquity))) {
                unrealizedPartialCashflows.add(new PartialCashflow(cashflow.getDate(), cashflow.getSignedOverallAmount(lfcy)));
              } else {
                unrealizedPartialCashflows.add(new PartialCashflow(cashflow.getDate(),
                    cashflow.getSignedRealizedAmount(lfcy, useDivestedCoeffInPartialCashflowCalculation, notDivestedPartEquity)));
              }
            }
          } else if (cashflow.isInstrumentEqualsTo(CashflowInstrumentEnum.DEBT)) {
            if (cashflow.isDateBeforeOrEqualsTo(dateOfLastDivestmentDebt)) {
              realizedPartialCashflows.add(new PartialCashflow(cashflow.getDate(),
                  Math.floor(cashflow.getSignedRealizedAmount(lfcy, useDivestedCoeffInPartialCashflowCalculation, divestedPartDebt))));
            }
            if (cashflow.isDateBeforeOrEqualsTo(dateOfLastValoDebt)) {
              if (cashflow.isTypeEqualsTo(CashflowTypeEnum.CURRENT_PROCEEDS) && (cashflow.getDate().getTime()
                  > dateOfLastDivestmentDebt.getTime())) {
                unrealizedPartialCashflows.add(new PartialCashflow(cashflow.getDate(), cashflow.getSignedOverallAmount(lfcy)));

              } else {
                unrealizedPartialCashflows.add(new PartialCashflow(cashflow.getDate(),
                    cashflow.getSignedRealizedAmount(lfcy, useDivestedCoeffInPartialCashflowCalculation, notDivestedPartDebt)));
              }
            }
          }
        }
      }
    } /**
     * --------------------------------------------------------------------------------------------------------
     * End of Loop 3
     * ---------------------------------------------------------------------------------------------------------
     */
    // add last Valo CF to unrealized Partial CF List + all partial CF List
    if (!dateOfLastValoEquity.equals(new Date(Long.MIN_VALUE))) {
      unrealizedPartialCashflows.add(new PartialCashflow(dateOfLastValoEquity, lastValoEquityAmount));
      allPartialCashflows.add(new PartialCashflow(dateOfLastValoEquity, lastValoEquityAmount));
    }
    if (!dateOfLastValoDebt.equals(new Date(Long.MIN_VALUE))) {
      unrealizedPartialCashflows.add(new PartialCashflow(dateOfLastValoDebt, lastValoDebtAmount));
      allPartialCashflows.add(new PartialCashflow(dateOfLastValoDebt, lastValoDebtAmount));
    }
    Map<String, List<PartialCashflow>> partialCashflowsMap = new HashMap<>();
    partialCashflowsMap.put("partialCashflows", realizedPartialCashflows);
    partialCashflowsMap.put("unrealizedPartialCashflows", unrealizedPartialCashflows);
    partialCashflowsMap.put("allPartialCashflows", allPartialCashflows);
    return partialCashflowsMap;

  }


  public Map<String, Double> calculateIRRIndicators(
      Map<String, List<PartialCashflow>> partialCashflowsMap) {

    List<PartialCashflow> partialCashflows = partialCashflowsMap.get("partialCashflows");
    List<PartialCashflow> unrealizedPartialCashflows = partialCashflowsMap.get(
        "unrealizedPartialCashflows");
    List<PartialCashflow> allPartialCashflows = partialCashflowsMap.get("allPartialCashflows");

    Comparator<PartialCashflow> comparator = new PartialCashflowComparator();

    // sort partial cashflow lists
    Collections.sort(partialCashflows, comparator);
    // sort partial cashflow lists
    Collections.sort(unrealizedPartialCashflows, comparator);
    // sort all partial cashflow lists
    Collections.sort(allPartialCashflows, comparator);

    // calculate grossIRR
    Double grossIrr = CalculationUtils.calculateIRR(partialCashflows);
    Double unrealizedGrossIrr = CalculationUtils.calculateIRR(unrealizedPartialCashflows);
    Double overallGrossIrr = CalculationUtils.calculateIRR(allPartialCashflows);

    Map<String, Double> irrMap = new HashMap<>();
    irrMap.put("grossIrr", grossIrr);
    irrMap.put("unrealizedGrossIrr", unrealizedGrossIrr);
    irrMap.put("overallGrossIrr", overallGrossIrr);
    return irrMap;

  }


  @Override
  public CompanyValuationParameters getValutionParameters() {
    CompanyValuationParameters valuationParameters = new CompanyValuationParameters();
    valuationParameters.setValuationMethodList(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.VALUATION_METHOD));
    return valuationParameters;
  }
}
