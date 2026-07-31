package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.converters.mappers.NoticeMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.financial.ComprehensiveIncomeStatement;
import com.africinvest.erp.domain.financial.FinancialPositionStatement;
import com.africinvest.erp.domain.fund.*;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.notice.DrawdownSubTypeRecord;
import com.africinvest.erp.domain.questConfig.CalculationKey;
import com.africinvest.erp.domain.questConfig.CalculationMode;
import com.africinvest.erp.dto.fund.*;
import com.africinvest.erp.enumerations.CashflowInstrumentEnum;
import com.africinvest.erp.enumerations.CashflowTypeEnum;
import com.africinvest.erp.exception.FundNotFoundException;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.repository.financial.ComprehensiveIncomeStatementRepository;
import com.africinvest.erp.repository.financial.FinancialPositionStatementRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.fund.ValuationHistoryRepository;
import com.africinvest.erp.repository.notice.DrawdownSubTypeRecordRepository;
import com.africinvest.erp.service.Fund.*;
import com.africinvest.erp.service.questConfig.IQuestConfigService;
import com.africinvest.utils.DateUtils;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ValuationSimulatorImpl implements IValuationSimulator {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());

  private final FundRepository fundRepository;
  private final NoticeMapper noticeMapper;
  private final ComprehensiveIncomeStatementRepository comprehensiveIncomeStatementRepository;
  private final FinancialPositionStatementRepository financialPositionStatementRepository;
  private final ValuationHistoryRepository valuationHistoryRepository;
  private final IFundPerformanceCisFormulasService fundPerformanceCisFormulasService;
  private final IFundPerformanceFpsFormulasService fundPerformanceFpsFormulasService;
  private final IFundPerformanceInvestorFormulasService fundPerformanceInvestorFormulasService;
  private final IFundPerformancePortfolioFormulasService fundPerformancePortfolioFormulasService;
  private final DrawdownSubTypeRecordRepository drawdownSubTypeRecordRepository;
  private final IQuestConfigService questConfigService;
  private final CalculationKey calculationKey = CalculationKey.VALUATION_SIMULATION_MODE;

  @Transactional
  public FundPerformance simulateFundPerformanceValuation(Long fundId,
      ValuationParametersDto valuationParams)
      throws FundNotFoundException, IllegalStatementException {

    Long calculationDateTimeStamp = valuationParams.getCalculationDate();
    Date calculationDateAtMidnight = DateUtils.setTimeToZero(new Date(calculationDateTimeStamp));
    Fund fund = fundRepository.findById(fundId).orElse(null);
    FundPerformance fundPerformance;
    if (fund == null) {
      throw new FundNotFoundException();
    } else {
      // Initial Values
      Map<String, Object> partialCashflowsMap = preparePartialCashflowMap(fund.getCashflows(),
          valuationParams);
      Map<String, Double> irrMap;
      FundSimulationIndicators fundSimulationIndicators = null;

      Date firstDayOfTheYearDate = DateUtils.getFirstDateOfYear(calculationDateAtMidnight);
      Date LastDayOfLastYearDate = DateUtils.getLastDateOfYear(
          DateUtils.addToDate(calculationDateAtMidnight, -1, 0, 0));
      fundPerformancePortfolioFormulasService.initialize(new FundSummaryPortfolioIndicators());
      FundSummaryPortfolioIndicators fundSummaryPortfolioIndicators = fundPerformancePortfolioFormulasService.
          calculateFundSummaryPortfolioIndicators(fundId, calculationDateAtMidnight);

      if (questConfigService.isApplicableValue(calculationKey, CalculationMode.CALCULATION_BASED_ON_INVESTOR_CASHFLOWS)) {
        logger.info("Simulating fund {} valuation based on investor cashflows", fundId);
        fundSimulationIndicators = simulateFundPerformanceValuationBasedOnCashflows(fundId, valuationParams, fund, calculationDateTimeStamp,
            fundSummaryPortfolioIndicators, calculationDateAtMidnight,
            partialCashflowsMap);
      } else {
        if (!questConfigService.isApplicableValue(calculationKey, CalculationMode.CALCULATION_BASED_ON_NOTICES)) {
          logger.warn("No applicable {} found in quest config, defaulting to notices", calculationKey);
        }
        logger.info("Simulating fund {} valuation based on notices", fundId);
        fundSimulationIndicators = simulateFundPerformanceValuationBasedOnNotice(fundId, valuationParams, firstDayOfTheYearDate,
            calculationDateAtMidnight, LastDayOfLastYearDate,
            fundSummaryPortfolioIndicators,
            fund, partialCashflowsMap);
      }
      irrMap = fundSimulationIndicators.irrCalculationStrategy().calculateGrossAndNetIrr();
      Double grossIrr = irrMap.get("grossIrr");
      Double netIrr = irrMap.get("netIrr");

      FundPerformanceBuilder fundPerformanceBuilder = new FundPerformanceBuilder();
      fundPerformanceBuilder
          .paidIn(fundSimulationIndicators.fundSummaryInvestorIndicators().getPaidIn())
          .distributed(fundSimulationIndicators.fundSummaryInvestorIndicators().getDistributed())
          .residualValue(fundSimulationIndicators.fundSummaryInvestorIndicators().getResidualValue())
          .totalValue(fundSimulationIndicators.fundSummaryInvestorIndicators().getTotalValue())
          .dpi(fundSimulationIndicators.fundSummaryInvestorIndicators().getDpi())
          .rvpi(fundSimulationIndicators.fundSummaryInvestorIndicators().getRvpi())
          .tvpi(fundSimulationIndicators.fundSummaryInvestorIndicators().getTvpi())
          .totalCommitted(fundSimulationIndicators.fundSummaryInvestorIndicators().getTotalCommitments())
          .fairValue(fundSummaryPortfolioIndicators.getFairValue())
          .grossIrr(grossIrr)
          .netIrr(netIrr)
          .remainingAvailbleForDrowdown(
              fundSimulationIndicators.fundSummaryInvestorIndicators().getRemainingAvailableForDrawdown())
          .investedInPortfolioCompanies(fundSummaryPortfolioIndicators.getTotalInvested())
          .totalInvestedInPortfolioCompanies(fundSummaryPortfolioIndicators.getTotalInvested())
          .netCapitalContributed(fundSimulationIndicators.fundSummaryInvestorIndicators().getNetCapitalContributed())
          .netOperatingExpenses(fundSimulationIndicators.fundSummaryCisIndicators().getNetOperatingExpenses())
          .realizedPortfolioGainsLosses(fundSimulationIndicators.fundSummaryCisIndicators().getRealizedPtfGL())
          .unrealizedPortfolioGainsLosses(fundSimulationIndicators.fundSummaryCisIndicators().getUnrealizedPtfGL())
          .navPTF(fundSimulationIndicators.fundSummaryCisIndicators().getNavPTF())
          .otherAssets(fundSimulationIndicators.fundSummaryFpsIndicators().getOtherAssets())
          .liabilities(fundSimulationIndicators.fundSummaryFpsIndicators().getLiabilities())
          .navAL(fundSimulationIndicators.fundSummaryFpsIndicators().getNavAl());
      fundPerformance = fundPerformanceBuilder.build();
    }
    return fundPerformance;
  }

  public FundSimulationIndicators simulateFundPerformanceValuationBasedOnNotice(Long fundId, ValuationParametersDto valuationParams,
      Date firstDayOfTheYearDate, Date calculationDateAtMidnight,
      Date LastDayOfLastYearDate, FundSummaryPortfolioIndicators fundSummaryPortfolioIndicators, Fund fund,
      Map<String, Object> partialCashflowsMap) {
    FundSummaryInvestorIndicators fundSummaryInvestorIndicators;
    GrossAndNetIrrCalculationStrategy irrCalculationStrategy;
    FundSummaryCisIndicators fundSummaryCisIndicators;
    FundSummaryFpsIndicators fundSummaryFpsIndicators;
    List<PartialCashflow> investorPartialCashflows;
    ComprehensiveIncomeStatement cisAtCalculationDate = comprehensiveIncomeStatementRepository
        .findTopByFund_IdAndIssueDateBetweenOrderByIssueDateDesc(fundId, firstDayOfTheYearDate,
            calculationDateAtMidnight);
    FinancialPositionStatement lastFps = financialPositionStatementRepository
        .findTopByFund_IdAndIssueDateBetweenOrderByIssueDateDesc(fundId, firstDayOfTheYearDate,
            calculationDateAtMidnight);
    ValuationHistory lastValuationHistory = valuationHistoryRepository.findByFund_IdAndCalculationDate(
        fundId, LastDayOfLastYearDate);
    fundPerformanceCisFormulasService.initialize(
        new FundSummaryCisIndicators(cisAtCalculationDate, lastValuationHistory));
    fundPerformanceFpsFormulasService.initialize(new FundSummaryFpsIndicators(lastFps));
    fundPerformanceInvestorFormulasService.initialize(new FundSummaryInvestorIndicators());
    fundSummaryFpsIndicators = fundPerformanceFpsFormulasService.calculateFundSummaryFpsIndicators(
        valuationParams, fundSummaryPortfolioIndicators);
    fundSummaryInvestorIndicators = fundPerformanceInvestorFormulasService.calculateFundSummaryInvestorIndicators(
        fundSummaryFpsIndicators, fundSummaryPortfolioIndicators, null,
        calculationDateAtMidnight, fund);
    fundSummaryCisIndicators = fundPerformanceCisFormulasService.calculateFundSummaryCisIndicators(
        fundSummaryInvestorIndicators);
    investorPartialCashflows = getInvestorPartialCashflowList(null,
        fundSummaryCisIndicators, calculationDateAtMidnight, fundId);
    irrCalculationStrategy = new IRRCalculationStrategyBasedOnNoticesAndInvestmentCf(
        investorPartialCashflows,
        lastValuationHistory,
        (List<PartialCashflow>) partialCashflowsMap.get("cashflowsAndLastValo")
    );
    return new FundSimulationIndicators(fundSummaryCisIndicators, fundSummaryFpsIndicators, fundSummaryInvestorIndicators,
        irrCalculationStrategy);


  }

  public FundSimulationIndicators simulateFundPerformanceValuationBasedOnCashflows(Long fundId, ValuationParametersDto valuationParams,
      Fund fund, Long calculationDateTimeStamp,
      FundSummaryPortfolioIndicators fundSummaryPortfolioIndicators, Date calculationDateAtMidnight,
      Map<String, Object> partialCashflowsMap) {
    List<PartialCashflow> investorPartialCashflows;
    Map<String, Object> mainIndicatorsAndInvestorCashflowsAndResidualInvestorCashflows;
    FundSummaryInvestorIndicators fundSummaryInvestorIndicators;
    FundSummaryCisIndicators fundSummaryCisIndicators;
    FundSummaryFpsIndicators fundSummaryFpsIndicators;
    GrossAndNetIrrCalculationStrategy irrCalculationStrategy;
    fundPerformanceFpsFormulasService.initialize(new FundSummaryFpsIndicators());
    fundPerformanceCisFormulasService.initialize(new FundSummaryCisIndicators());
    fundPerformanceInvestorFormulasService.initialize(new FundSummaryInvestorIndicators());
    Set<CapitalCallAndDist> capitalCallAndDistSet = fund.getCapitalCallsAndDistributions();
    mainIndicatorsAndInvestorCashflowsAndResidualInvestorCashflows = calculateMainIndicatorsAndPrepareInvestorAndResidualCashflows(
        capitalCallAndDistSet, calculationDateTimeStamp);
    fundSummaryFpsIndicators = fundPerformanceFpsFormulasService.calculateFundSummaryFpsIndicators(
        valuationParams, fundSummaryPortfolioIndicators);
    fundSummaryInvestorIndicators = fundPerformanceInvestorFormulasService.calculateFundSummaryInvestorIndicators
        (fundSummaryFpsIndicators, fundSummaryPortfolioIndicators,
            mainIndicatorsAndInvestorCashflowsAndResidualInvestorCashflows,
            calculationDateAtMidnight, fund);
    fundSummaryCisIndicators = fundPerformanceCisFormulasService.calculateFundSummaryCisIndicators(
        fundSummaryInvestorIndicators);
    investorPartialCashflows = getInvestorPartialCashflowList(
        mainIndicatorsAndInvestorCashflowsAndResidualInvestorCashflows,
        fundSummaryCisIndicators, calculationDateAtMidnight, fundId);
    irrCalculationStrategy = new IRRCalculationStrategyBasedOnInvestorCfAndInvestmentCf(
        investorPartialCashflows,
        (Map<Investor, PartialCashflow>) mainIndicatorsAndInvestorCashflowsAndResidualInvestorCashflows
            .get("residualInvestorCashflowMap"),
        (List<PartialCashflow>) partialCashflowsMap.get("cashflowsAndLastValo"));
    return new FundSimulationIndicators(fundSummaryCisIndicators, fundSummaryFpsIndicators, fundSummaryInvestorIndicators,
        irrCalculationStrategy);
  }


  public Map<String, Object> calculateMainIndicatorsAndPrepareInvestorAndResidualCashflows(
      Set<CapitalCallAndDist> capitalCallsAndDistributions, long calculationDate) {

    HashMap<Investor, PartialCashflow> residualInvestorCashflowMap = new HashMap<>();
    List<PartialCashflow> investorCashflows = new ArrayList<PartialCashflow>();
    PartialCashflow investorCashflow = null;
    double paidIn = 0;
    double distributed = 0;
    for (CapitalCallAndDist cap : capitalCallsAndDistributions) {
      // calculate Paid in + add capital call to investor CF
      if (cap.isCapitalCall() && cap.getDate().getTime() <= calculationDate) {
        paidIn = paidIn + cap.getSignedAmount();
        investorCashflows.add(new PartialCashflow(cap.getDate(), cap.getSignedAmount()));
        // calculate distributions + add distribution to
      } else if (cap.isDistribution() && cap.getDate().getTime() <= calculationDate) {
        distributed = distributed + cap.getSignedAmount();
        investorCashflows.add(new PartialCashflow(cap.getDate(), cap.getSignedAmount()));
      } else if (cap.isResidualValue() && cap.getDate().getTime() <= calculationDate) {
        investorCashflow = residualInvestorCashflowMap.get(cap.getInvestor());
        if (investorCashflow == null) {
          residualInvestorCashflowMap.put(cap.getInvestor(),
              new PartialCashflow(cap.getDate(), cap.getSignedAmount()));
        } else {
          if (cap.getDate().getTime() >= investorCashflow.getDate().getTime()) {
            residualInvestorCashflowMap.put(cap.getInvestor(),
                new PartialCashflow(cap.getDate(), cap.getSignedAmount()));
          }
        }
      }

    }
    Map<String, Object> mainIndicatorsAndCashflowsMap = new HashMap<String, Object>();
    mainIndicatorsAndCashflowsMap.put("paidIn", paidIn);
    mainIndicatorsAndCashflowsMap.put("distributed", distributed);
    mainIndicatorsAndCashflowsMap.put("residualInvestorCashflowMap", residualInvestorCashflowMap);
    mainIndicatorsAndCashflowsMap.put("investorCashflows", investorCashflows);
    return mainIndicatorsAndCashflowsMap;

  }

  public List<PartialCashflow> findDrawdownSubTypesSkipEqIntAndTransformToPartialCashflowList(
      Long fundId, Date calculationDate) {
    List<DrawdownSubTypeRecord> drawdownSubTypeRecords = drawdownSubTypeRecordRepository.findByFundIdBeforeDate(
        fundId, calculationDate);
    List<PartialCashflow> partialCashflows = drawdownSubTypeRecords.stream().filter(
            r -> !r.getDrawdownSubType().getInvestorCashflowType().getCode()
                .equalsIgnoreCase("equalization interest"))
        .map(noticeMapper::drawdownSubTypeRecordToPartialCashflow)
        .collect(Collectors.toList());
    return partialCashflows;
  }

  public Map<String, Object> preparePartialCashflowMap(Collection<FundCashflow> cashflows,
      ValuationParametersDto valuationParams) {

    HashMap<Company, PartialCashflow> valuationEquityCashFlowMap = new HashMap<>();
    HashMap<Company, PartialCashflow> valuationDebtCashFlowMap = new HashMap<>();
    HashMap<Company, PartialCashflow> valuationEquityCashFlowFcyMap = new HashMap<>();
    HashMap<Company, PartialCashflow> valuationDebtCashFlowFcyMap = new HashMap<>();
    List<PartialCashflow> cashflowsAndLastValo = new ArrayList<PartialCashflow>();
    Date calculationDate = new Date(valuationParams.getCalculationDate());

    // calculate Fair Value
    for (FundCashflow fc : cashflows) {

      // save last valo forEach company
      PartialCashflow fundCashflow = null;
      if (fc.isTypeEqualsTo(CashflowTypeEnum.VALUATION) && fc.isDateBeforeOrEqualsTo(
          calculationDate)) {
        if (fc.isInstrumentEqualsTo(CashflowInstrumentEnum.EQUITY)) {
          fundCashflow = valuationEquityCashFlowMap.get(fc.getCompany());
          if (fundCashflow == null || fc.getDate().getTime() >= fundCashflow.getDate().getTime()) {
            valuationEquityCashFlowMap.put(fc.getCompany(),
                new PartialCashflow(fc.getDate(), fc.getSignedAmountInFcy()));
            valuationEquityCashFlowFcyMap.put(fc.getCompany(),
                new PartialCashflow(fc.getDate(), fc.getSignedAmountInFcy()));
          }
        } else { // if Valo DEBT
          fundCashflow = valuationDebtCashFlowMap.get(fc.getCompany());
          if (fundCashflow == null || fc.getDate().getTime() >= fundCashflow.getDate().getTime()) {
            valuationDebtCashFlowMap.put(fc.getCompany(),
                new PartialCashflow(fc.getDate(), fc.getSignedAmountInFcy()));
            valuationDebtCashFlowFcyMap.put(fc.getCompany(),
                new PartialCashflow(fc.getDate(), fc.getSignedAmountInFcy()));
          }
        }
      } else if (!fc.isTypeEqualsTo(CashflowTypeEnum.VALUATION) // ?????
          && fc.isDateBeforeOrEqualsTo(calculationDate)) {
        cashflowsAndLastValo.add(new PartialCashflow(fc.getDate(), fc.getSignedAmountInFcy()));

      }
    }

    cashflowsAndLastValo.addAll(valuationEquityCashFlowMap.values());
    cashflowsAndLastValo.addAll(valuationDebtCashFlowMap.values());

    Map<String, Object> valuationCashflowMap = new HashMap<String, Object>();
    valuationCashflowMap.put("valuationEquityCashFlowMap", valuationEquityCashFlowMap);
    valuationCashflowMap.put("valuationDebtCashFlowMap", valuationDebtCashFlowMap);
    valuationCashflowMap.put("valuationEquityCashFlowFcyMap", valuationEquityCashFlowFcyMap);
    valuationCashflowMap.put("valuationDebtCashFlowFcyMap", valuationDebtCashFlowFcyMap);
    valuationCashflowMap.put("cashflowsAndLastValo", cashflowsAndLastValo);
    return valuationCashflowMap;

  }

  private List<PartialCashflow> getInvestorPartialCashflowList(
      Map<String, Object> mainIndicatorsAndInvestorCashflowsAndResidualInvestorCashflows,
      FundSummaryCisIndicators fundSummaryCisIndicators,
      Date calculationDate,
      Long fundId
  ) {
    List<PartialCashflow> partialCashflowList = new ArrayList<>();
    if (mainIndicatorsAndInvestorCashflowsAndResidualInvestorCashflows != null) {
      partialCashflowList = (List<PartialCashflow>) mainIndicatorsAndInvestorCashflowsAndResidualInvestorCashflows.get(
          "investorCashflows");
    } else {
      partialCashflowList = findDrawdownSubTypesSkipEqIntAndTransformToPartialCashflowList(
          fundId, calculationDate);
      partialCashflowList.add(
          new PartialCashflow(calculationDate, fundSummaryCisIndicators.getNavPTF()));
    }

    return partialCashflowList;
  }


  public record FundSimulationIndicators(FundSummaryCisIndicators fundSummaryCisIndicators,
                                         FundSummaryFpsIndicators fundSummaryFpsIndicators,
                                         FundSummaryInvestorIndicators fundSummaryInvestorIndicators,
                                         GrossAndNetIrrCalculationStrategy irrCalculationStrategy) {

  }


}
