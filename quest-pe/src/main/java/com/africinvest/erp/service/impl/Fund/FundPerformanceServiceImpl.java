package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.beans.InvestorPortalSession;
import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.FundMapper;
import com.africinvest.erp.converters.mappers.PortfolioMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.*;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deal.DealPortfolioFilterDto;
import com.africinvest.erp.dto.deal.DealPortfolioWithPerformanceSimulationDto;
import com.africinvest.erp.dto.fundRaising.FundShareholdingDto;
import com.africinvest.erp.dto.investor.InvestorPortalFundChartPerformanceDto;
import com.africinvest.erp.dto.investor.InvestorPortalFundPerformance;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.PortfolioHistoryRepository;
import com.africinvest.erp.repository.deal.PortfolioPerformanceSimulationHistoryRepository;
import com.africinvest.erp.repository.fund.CapitalCallAndDistRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.fund.FundShareholdingRepository;
import com.africinvest.erp.repository.fund.ValuationHistoryRepository;
import com.africinvest.erp.repository.investor.InvestorVehicleRepository;
import com.africinvest.erp.service.Fund.IFundPerformanceService;
import com.africinvest.erp.service.Fund.IFundShareholdingService;
import com.africinvest.erp.service.Parameter.IForexService;
import com.africinvest.utils.CalculationUtils;
import com.africinvest.utils.comparators.PartialCashflowComparator;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FundPerformanceServiceImpl implements IFundPerformanceService {

  private final FundRepository fundRepository;
  private final PortfolioMapper portfolioMapper;
  private final DealRepository dealRepository;
  private final InvestorPortalSession investorSessionBean;
  private final IForexService forexService;
  private final FundShareholdingRepository fundShareholdingRepo;
  private final IFundShareholdingService fundShareholdingService;
  private final CapitalCallAndDistRepository ccAndDistRepository;
  private final ValuationHistoryRepository valuationHistoryRepository;
  private final PortfolioPerformanceSimulationHistoryRepository portfolioPerformanceSimulationHistoryRepository;
  private final PortfolioHistoryRepository portfolioHistoryRepository;
  private final PartialCashflowComparator partialCashflowComparator = new PartialCashflowComparator();
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final FundUtilsService fundUtilsService;
  private final FundShareholdingRepository shareholdersRepository;
  private final InvestorVehicleRepository investorVehicleRepository;
  private final FundMapper fundMapper;

  private HashMap<Long, HashMap<String, Double>> calculateSumOfCommitmentsByFund(
      List<FundShareholding> investorFundShareholdingList, Long investorId) {
    HashMap<Long, HashMap<String, Double>> commitmentsMap = new HashMap<>();
    HashMap<String, Double> commitmentItemMap;
    for (FundShareholding shareholding : investorFundShareholdingList) {
      commitmentItemMap = commitmentsMap.get(shareholding.getFund().getId());
      if (commitmentItemMap != null) {
        if (shareholding.getInvestor().getId().equals(investorId)) {
          commitmentItemMap.put("investor",
              commitmentItemMap.get("investor") + shareholding.getCommitment());
        }
        commitmentItemMap.put("total",
            commitmentItemMap.get("total") + shareholding.getCommitment());

      } else {
        commitmentItemMap = new HashMap<>();
        if (shareholding.getInvestor().getId().equals(investorId)) {
          commitmentItemMap.put("investor", shareholding.getCommitment());
        } else {
          commitmentItemMap.put("investor", 0d);
        }
        commitmentItemMap.put("total", shareholding.getCommitment());
        commitmentsMap.put(shareholding.getFund().getId(), commitmentItemMap);
      }
    }
    return commitmentsMap;
  }

  private Double calculateFundNetIrrFromInvestorCashflows(
      List<CapitalCallAndDist> investorCashflows, Long fundId) {
    List<PartialCashflow> partialCashflows = new ArrayList<>();
    CapitalCallAndDist lastResidualValue = null;
    for (CapitalCallAndDist cf : investorCashflows) {
      if (!cf.getFund().getId().equals(fundId)) {
        continue;
      }
      if (cf.isResidualValue()) {
        if (lastResidualValue == null || cf.getDate().getTime() > lastResidualValue.getDate()
            .getTime()) {
          lastResidualValue = cf;
        }
      } else {
        partialCashflows.add(new PartialCashflow(cf.getDate(), cf.getSignedAmount()));
      }
    }
    if (lastResidualValue != null) {
      partialCashflows.add(
          new PartialCashflow(lastResidualValue.getDate(), lastResidualValue.getSignedAmount()));
    }

    Collections.sort(partialCashflows, partialCashflowComparator);

    return CalculationUtils.calculateIRR(partialCashflows);
  }

  private Double getFundGrossIrrFromLastValuations(Fund fund) {
    ValuationHistory lastValuation = null;
    Double grossIrr = null;
    for (ValuationHistory valuation : fund.getValuations()) {
      if (lastValuation == null
          || lastValuation.getCalculationDate().getTime() < valuation.getCalculationDate()
          .getTime()) {
        lastValuation = valuation;
      }
    }
    if (lastValuation != null) {
      grossIrr = lastValuation.getGrossIrr();
    }
    return grossIrr;
  }

  private Map<String, Object> calculateOverallInvestorFundPerformance(
      List<InvestorPortalFundPerformance> investorFundPerfList,
      Date calculationDate) {
    boolean isAllFundsHavingSameCurrencyEur = investorFundPerfList.stream().map(
            InvestorPortalFundPerformance::getCurrency).
        distinct().allMatch(c -> c.equals("EUR"));
    Map<String, Double> lastFxRates = forexService.getRecentRates(calculationDate);
    double targetCurrRate = lastFxRates.get("EUR");
    double fxCoeff = 1d;
    double sourceCurrRate;
    InvestorPortalFundPerformance overallPerf = new InvestorPortalFundPerformance();
    for (InvestorPortalFundPerformance perf : investorFundPerfList) {
      if (!isAllFundsHavingSameCurrencyEur) {
        sourceCurrRate = lastFxRates.get(perf.getCurrency());
        fxCoeff = targetCurrRate / sourceCurrRate;
      }
      overallPerf.setDistributedCapital(
          perf.getDistributedCapital() * fxCoeff + overallPerf.getDistributedCapital());
      overallPerf.setPaidInCapital(
          perf.getPaidInCapital() * fxCoeff + overallPerf.getPaidInCapital());
      overallPerf.setFundSize(perf.getFundSize() * fxCoeff + overallPerf.getFundSize());
      overallPerf.setTotalValue(perf.getTotalValue() * fxCoeff + overallPerf.getTotalValue());
      overallPerf.setUncalledCapital(
          perf.getUncalledCapital() * fxCoeff + overallPerf.getUncalledCapital());
      overallPerf.setInvestorCommitments(
          perf.getInvestorCommitments() * fxCoeff + overallPerf.getInvestorCommitments());
      Double overallPerfResidualValue = overallPerf.getResidualValue() == null ? 0d : overallPerf.getResidualValue();
      overallPerf.setResidualValue(perf.getResidualValue() == null ? overallPerfResidualValue :
          perf.getResidualValue() * fxCoeff + overallPerfResidualValue);
    }
    if (overallPerf.getInvestorCommitments() > 0) {
      overallPerf.setPaidInPercentage((float) Math
          .round((Math.abs(overallPerf.getPaidInCapital()) / overallPerf.getInvestorCommitments())
              * 10000)
          / 100);
    }
    if (overallPerf.getFundSize() > 0) {
      overallPerf.setHeldPercentage(
          (float) Math.round(
              (overallPerf.getInvestorCommitments() / overallPerf.getFundSize()) * 10000)
              / 100);
    }
    if (Math.abs(overallPerf.getPaidInCapital()) > 0) {
      overallPerf.setRvpi(
          Math.abs(overallPerf.getResidualValue() / overallPerf.getPaidInCapital()));
      overallPerf.setDpi(
          Math.abs(overallPerf.getDistributedCapital() / overallPerf.getPaidInCapital()));
      overallPerf.setTvpi(Math.abs(overallPerf.getTotalValue() / overallPerf.getPaidInCapital()));
    }
    ObjectMapper m = new ObjectMapper();
    return m.convertValue(overallPerf, Map.class);

  }


  @Override
  public List<InvestorPortalFundChartPerformanceDto> getInvestorPortalFundsChartPerformance(
      Date calculationDate, Long... invsId) {

    List<InvestorPortalFundChartPerformanceDto> fundChartPerformance = new ArrayList<>();
    Long investorId = invsId.length > 0 ? invsId[0] : investorSessionBean.getActiveInvestor().getId();
    Set<Fund> funds = getFundsByInvestorIdWhereClosingDateBeforeCurrentDate(investorId);
    for (Fund fund : funds) {
      ValuationHistory valuation = valuationHistoryRepository.findTopByCalculationDateIsLessThanEqualAndFundIdOrderByCalculationDateDesc(
          calculationDate, fund.getId());
      InvestorPortalFundChartPerformanceDto dto = null;
      int year = calculationDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate().getYear();
      dto = valuation != null ? new InvestorPortalFundChartPerformanceDto(year, fund.getShortName(),
          valuation.getDistributed(), valuation.getResidualValue(), valuation.getPaidIn())
          : new InvestorPortalFundChartPerformanceDto(year, fund.getShortName());
      fundChartPerformance.add(dto);
    }
    return fundChartPerformance;
  }

  @Override
  public Set<Fund> getFundsByInvestorIdWhereClosingDateBeforeCurrentDate(Long investorId) {
    Date currentDate = new Date();
    Set<Fund> filteredFunds = new HashSet<>();
    List<InvestorVehicle> investorVehicles = investorVehicleRepository.findVehiclesByInvestor(investorId);
    List<Long> ids = investorVehicles.stream().map(AfricinvestEntity::getId).collect(Collectors.toList());
    ids.add(investorId);
    List<FundShareholding> shareholders = shareholdersRepository.findShareholdersByInvestorIdIn(ids);
    for (FundShareholding shareholding : shareholders) {
      if (shareholding.getClosingDate().getTime() <= currentDate.getTime()) {
        filteredFunds.add(shareholding.getFund());
      }
    }
    return filteredFunds;
  }

  @Override
  @Transactional
  public ResultListWrapper<InvestorPortalFundPerformance> getFundsPerformanceByInvestor(
      int pageNumber,
      Date calculationDate, int itemPerPage, Long... invsId) {

    List<InvestorPortalFundPerformance> fundPerformanceList = new ArrayList<>();
    Long investorId = invsId.length > 0 ? invsId[0] : investorSessionBean.getActiveInvestor().getId();
    Collection<FundShareholdingDto> fundShareholdingsList = fundShareholdingService
        .getFundShareholdingsByInvestorIdPage(investorId, 1, Integer.MAX_VALUE, calculationDate)
        .getResults();

    List<Fund> investorFunds = fundRepository.findFundsByInvestor(investorId);
    List<FundShareholding> shareholdingOfInvestorFunds = fundShareholdingRepo
        .findShareholdingOfInvestorFunds(investorId);
    List<CapitalCallAndDist> investorCashflows = ccAndDistRepository.findByInvestorId(investorId);
    HashMap<Long, HashMap<String, Double>> investorFundsCommitmentsMap = calculateSumOfCommitmentsByFund(
        shareholdingOfInvestorFunds, investorId);
    HashMap<Long, Fund> investorFundsMap = new HashMap<>();
    for (Fund fund : investorFunds) {
      investorFundsMap.put(fund.getId(), fund);
    }

    for (FundShareholdingDto sh : fundShareholdingsList) {
      Fund fund = investorFundsMap.get(sh.getFund().getId());
      if (fund != null) {
        InvestorPortalFundPerformance fundPerformance = getInvestorPortalFundPerformance(sh, fund,
            investorFundsCommitmentsMap, investorCashflows);
        fundPerformanceList.add(fundPerformance);
      }
    }

    Map<String, Object> overallPerf = calculateOverallInvestorFundPerformance(fundPerformanceList,
        calculationDate);
    Long count = fundRepository.countFundsByInvestor(investorId);
    ResultListWrapper<InvestorPortalFundPerformance> result = new ResultListWrapper<>(
        count, fundPerformanceList);
    result.setTotals(overallPerf);
    return result;
  }

  public InvestorPortalFundPerformance getInvestorPortalFundPerformance(FundShareholdingDto sh, Fund fund,
      HashMap<Long, HashMap<String, Double>> investorFundsCommitmentsMap, List<CapitalCallAndDist> investorCashflows) {
    Calendar cal = Calendar.getInstance();
    InvestorPortalFundPerformance fundPerformance = new InvestorPortalFundPerformance();
    double paidInCapital = Math.abs(sh.getStats().getPaidIn());
    Date firstClosingDate = fund.getFirstClosingDate();
    double distributedCapital = Math.abs(sh.getStats().getDistributed());
    double residualCapital = Math.abs(sh.getStats().getResidualValue());
    fundPerformance.setPaidInCapital(-paidInCapital);
    fundPerformance.setDistributedCapital(distributedCapital);
    fundPerformance.setResidualValue(residualCapital);
    fundPerformance.setDpi(sh.getStats().getDpi());
    fundPerformance.setRvpi(sh.getStats().getRvpi());
    fundPerformance.setTvpi(sh.getStats().getTvpi());

    double totalCommittedCapital = investorFundsCommitmentsMap.get(fund.getId()).get("total");
    double investorCommitments = investorFundsCommitmentsMap.get(fund.getId()).get("investor");

    double uncalledCapital = investorCommitments - paidInCapital;
    fundPerformance.setId(fund.getId());
    fundPerformance.setFundShortName(fund.getShortName());
    if (firstClosingDate != null) {
      cal.setTime(firstClosingDate);
      fundPerformance.setYear(cal.get(Calendar.YEAR));
    }
    fundPerformance.setCurrency(fund.getCurrency().getName());
    fundPerformance.setFundSize(totalCommittedCapital);
    fundPerformance.setUncalledCapital(uncalledCapital);

    fundPerformance.setInvestorCommitments(investorCommitments);
    if (investorCommitments > 0) {
      fundPerformance
          .setPaidInPercentage(
              (float) Math.round((paidInCapital / investorCommitments) * 10000) / 100);
    }
    if (totalCommittedCapital > 0) {
      fundPerformance.setHeldPercentage(
          (float) Math.round((investorCommitments / totalCommittedCapital) * 10000) / 100);
    }

    Double netIrrResult = calculateFundNetIrrFromInvestorCashflows(investorCashflows, fund.getId());
    Double netIrr = netIrrResult == null ? null : Math.round(netIrrResult * 1000) / 10d;

    Double grossIrr = getFundGrossIrrFromLastValuations(fund);
    double totalValue = distributedCapital + sh.getStats().getResidualValue();
    fundPerformance.setTotalValue(totalValue);
    fundPerformance.setGrossIRR(grossIrr);
    fundPerformance.setNetIRR(netIrr);
    return fundPerformance;
  }

  @Override
  public ResultListWrapper<DealPortfolioWithPerformanceSimulationDto> getFilteredInvestorDealPortfolio(
      int page,
      Date calculationDate, DealPortfolioFilterDto filter, int lfcy, int itemsPerPage)
      throws IllegalStatementException {
    if (filter.getFund().isEmpty()) {
      List<Fund> funds;
      Long investorId = investorSessionBean.getActiveInvestor().getId();
      funds = fundRepository.findFundsByInvestor(investorId);
      for (Fund fund : funds) {
        filter.getFund().add(africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(fund));
      }
    }
    ResultListWrapper<Deal> deals = fundUtilsService.extractDeals(page, filter, itemsPerPage, true);
    return fundUtilsService.simulatePortfolioDealsPerformance(deals, calculationDate, lfcy);
  }


}
