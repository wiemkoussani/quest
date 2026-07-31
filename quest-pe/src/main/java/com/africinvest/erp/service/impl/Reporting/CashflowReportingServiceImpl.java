package com.africinvest.erp.service.impl.Reporting;

import com.africinvest.erp.domain.fund.CapitalCallAndDist;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.dto.cashflow.CashflowDistributionStatsDto;
import com.africinvest.erp.dto.fund.CapitalCallAndDistFilter;
import com.africinvest.erp.dto.reporting.CashflowReportingFilterDto;
import com.africinvest.erp.enumerations.CashflowInstrumentEnum;
import com.africinvest.erp.enumerations.CashflowTypeEnum;
import com.africinvest.erp.enumerations.InvestorCashflowTypeEnum;
import com.africinvest.erp.repository.fund.CapitalCallAndDistRepository;
import com.africinvest.erp.repository.fund.FundCashflowRepository;
import com.africinvest.erp.service.Parameter.IForexService;
import com.africinvest.erp.service.Reporting.ICashflowReportingService;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CashflowReportingServiceImpl implements ICashflowReportingService {

  private final FundCashflowRepository fundCashflowRepository;

  private final IForexService forexService;

  private final CapitalCallAndDistRepository capitalCallAndDistRepository;

  @Override
  @Transactional
  public List<CashflowDistributionStatsDto> getfilteredFundCashflowsDistributionByTransactionNature(
      CashflowReportingFilterDto filter) {
    List<CashflowDistributionStatsDto> cashflowStats = new ArrayList<>();
    List<FundCashflow> fundCashflows = (List<FundCashflow>) fundCashflowRepository
        .findFundCashflowCustom(filter.getFunds(), new ArrayList<>(),
            filter.getCompanies(), filter.getStartDate(), filter.getEndDate(), false, null, false)
        .getResults();
    Map<String, Double> lastFxRates = forexService.getRecentRates(new Date());
    double euroRate = lastFxRates.get("EUR");
    Fund fund;
    double euroRateCoeff;
    Double investedAmountInEur;
    Currency currency;
    List<FundCashflow> lastEquityValuations = new ArrayList<>();
    List<FundCashflow> lastDebtValuations = new ArrayList<>();
    for (FundCashflow fundCashflow : fundCashflows) {
      if (fundCashflow.getTransactionNature().getType().equals(CashflowTypeEnum.VALUATION)) {
        setValuationCashflows(fundCashflow, lastEquityValuations, lastDebtValuations);
      } else {
        fund = fundCashflow.getFund();
        currency = fund.getCurrency();
        euroRateCoeff = euroRate / lastFxRates.get(currency.getName());
        investedAmountInEur = fundCashflow.getAmountInFcy() * euroRateCoeff;
        CashflowDistributionStatsDto fcTypeStat = new CashflowDistributionStatsDto(
            fundCashflow.getTransactionNature().getType().toString());
        if (!cashflowStats.contains(fcTypeStat)) {
          fcTypeStat.setAmount(investedAmountInEur);
          CashflowDistributionStatsDto fcCodeStat = new CashflowDistributionStatsDto(
              fundCashflow.getTransactionNature().getCode());
          fcCodeStat.setAmount(investedAmountInEur);
          fcTypeStat.getNodes().add(fcCodeStat);
          cashflowStats.add(fcTypeStat);
        } else {
          Integer index = cashflowStats.indexOf(fcTypeStat);
          cashflowStats.get(index).addAmount(investedAmountInEur);
          List<CashflowDistributionStatsDto> subCfStats = cashflowStats.get(index).getNodes();
          CashflowDistributionStatsDto fcCodeStat = new CashflowDistributionStatsDto(
              fundCashflow.getTransactionNature().getCode());
          if (!subCfStats.contains(fcCodeStat)) {
            fcCodeStat.setAmount(investedAmountInEur);
            subCfStats.add(fcCodeStat);
          } else {
            Integer subIndex = subCfStats.indexOf(fcCodeStat);
            subCfStats.get(subIndex).addAmount(investedAmountInEur);
          }
        }
      }
    }
    CashflowDistributionStatsDto valuationCashflowStat = new CashflowDistributionStatsDto(
        CashflowTypeEnum.VALUATION.toString());
    if (lastEquityValuations.isEmpty()) {
      lastEquityValuations = (List<FundCashflow>) fundCashflowRepository
          .findLastValuationCashflowsByInstrument(filter.getFunds(), filter.getCompanies(),
              filter.getEndDate(), CashflowInstrumentEnum.EQUITY)
          .getResults();
    }
    if (lastDebtValuations.isEmpty()) {
      lastDebtValuations = (List<FundCashflow>) fundCashflowRepository
          .findLastValuationCashflowsByInstrument(filter.getFunds(), filter.getCompanies(),
              filter.getEndDate(), CashflowInstrumentEnum.DEBT)
          .getResults();
    }

    setValuationCashflowStat(lastFxRates, euroRate, lastEquityValuations, valuationCashflowStat);

    setValuationCashflowStat(lastFxRates, euroRate, lastDebtValuations, valuationCashflowStat);
    if (valuationCashflowStat.getAmount() != 0) {
      cashflowStats.add(valuationCashflowStat);
    }
    return cashflowStats;
  }

  public void setValuationCashflowStat(Map<String, Double> lastFxRates, double euroRate, List<FundCashflow> Valuations,
      CashflowDistributionStatsDto valuationCashflowStat) {
    Fund fund;
    Currency currency;
    double euroRateCoeff;
    Double investedAmountInEur;
    for (FundCashflow valuationCashflow : Valuations) {
      fund = valuationCashflow.getFund();
      currency = fund.getCurrency();
      euroRateCoeff = euroRate / lastFxRates.get(currency.getName());
      investedAmountInEur = valuationCashflow.getAmountInFcy() * euroRateCoeff;
      valuationCashflowStat.addAmount(investedAmountInEur);
      CashflowDistributionStatsDto subCashflowStat = new CashflowDistributionStatsDto(
          valuationCashflow.getTransactionNature().getCode());
      if (!valuationCashflowStat.getNodes().contains(subCashflowStat)) {
        subCashflowStat.setAmount(investedAmountInEur);
        valuationCashflowStat.getNodes().add(subCashflowStat);
      } else {
        Integer subIndex = valuationCashflowStat.getNodes().indexOf(subCashflowStat);
        valuationCashflowStat.getNodes().get(subIndex).addAmount(investedAmountInEur);
      }
    }
  }

  public void setValuationCashflows(FundCashflow fundCashflow, List<FundCashflow> lastEquityValuations,
      List<FundCashflow> lastDebtValuations) {
    if (fundCashflow.getTransactionNature().getInstrument()
        .equals(CashflowInstrumentEnum.EQUITY)) {
      if (lastEquityValuations.isEmpty()) {
        lastEquityValuations.add(fundCashflow);
      } else {
        if (lastEquityValuations.get(0).getDate().equals(fundCashflow.getDate())) {
          lastEquityValuations.add(fundCashflow);
        }
      }
    }
    if (fundCashflow.getTransactionNature().getInstrument()
        .equals(CashflowInstrumentEnum.DEBT)) {
      if (lastDebtValuations.isEmpty()) {
        lastDebtValuations.add(fundCashflow);
      } else {
        if (lastDebtValuations.get(0).getDate().equals(fundCashflow.getDate())) {
          lastDebtValuations.add(fundCashflow);
        }
      }
    }
  }

  @Override
  @Transactional
  public List<CashflowDistributionStatsDto> getfilteredCapitalCallAndDistDistributionByCashflowType(
      CashflowReportingFilterDto filter) {
    List<CashflowDistributionStatsDto> cashflowStats = new ArrayList<>();
    List<CapitalCallAndDist> capitalCallsDistributions = getCapitalCallAndDists(filter);
    Map<String, Double> lastFxRates = forexService.getRecentRates(new Date());
    double euroRate = lastFxRates.get("EUR");
    Fund fund;
    double euroRateCoeff;
    Double investedAmountInEur;
    Currency currency;
    for (CapitalCallAndDist investorCashflow : capitalCallsDistributions) {
      if (!investorCashflow.getTypeCashflow().getType()
          .equals(InvestorCashflowTypeEnum.RESIDUAL_VALUE)) {
        fund = investorCashflow.getFund();
        currency = fund.getCurrency();
        euroRateCoeff = euroRate / lastFxRates.get(currency.getName());
        investedAmountInEur = investorCashflow.getAmount() * euroRateCoeff;
        CashflowDistributionStatsDto cdTypeStat = new CashflowDistributionStatsDto(
            investorCashflow.getTypeCashflow().getType().toString());
        if (!cashflowStats.contains(cdTypeStat)) {
          cdTypeStat.setAmount(investedAmountInEur);
          CashflowDistributionStatsDto cdCodeStat = new CashflowDistributionStatsDto(
              investorCashflow.getTypeCashflow().getCode());
          cdCodeStat.setAmount(investedAmountInEur);
          cdTypeStat.getNodes().add(cdCodeStat);
          cashflowStats.add(cdTypeStat);
        } else {
          Integer index = cashflowStats.indexOf(cdTypeStat);
          cashflowStats.get(index).addAmount(investedAmountInEur);
          List<CashflowDistributionStatsDto> subCfStats = cashflowStats.get(index).getNodes();
          CashflowDistributionStatsDto cdCodeStat = new CashflowDistributionStatsDto(
              investorCashflow.getTypeCashflow().getCode());
          if (!subCfStats.contains(cdCodeStat)) {
            cdCodeStat.setAmount(investedAmountInEur);
            subCfStats.add(cdCodeStat);
          } else {
            Integer subIndex = subCfStats.indexOf(cdCodeStat);
            subCfStats.get(subIndex).addAmount(investedAmountInEur);
          }
        }
      }
    }
    List<CapitalCallAndDist> lastRVCashflows = getLastResidualValueCashflows(filter,
        capitalCallsDistributions);
    CashflowDistributionStatsDto RVCashflowStat = getCashflowDistributionStatsDto(filter, lastRVCashflows,
        euroRate, lastFxRates);
    if (RVCashflowStat.getAmount() != 0) {
      cashflowStats.add(RVCashflowStat);
    }
    return cashflowStats;
  }

  private List<CapitalCallAndDist> getLastResidualValueCashflows(CashflowReportingFilterDto filter,
      List<CapitalCallAndDist> capitalCallsDistributions) {
    List<CapitalCallAndDist> lastRVCashflows = new ArrayList<>();
    for (CapitalCallAndDist investorCashflow : capitalCallsDistributions) {
      if (investorCashflow.getTypeCashflow().getType()
          .equals(InvestorCashflowTypeEnum.RESIDUAL_VALUE)) {
        if (lastRVCashflows.isEmpty()) {
          lastRVCashflows.add(investorCashflow);
        } else {
          if (lastRVCashflows.get(0).getDate().equals(investorCashflow.getDate())) {
            lastRVCashflows.add(investorCashflow);
          }
        }
      }
    }
    if (lastRVCashflows.isEmpty()) {
      lastRVCashflows = (List<CapitalCallAndDist>) capitalCallAndDistRepository
          .findLastResidualValueCapitalCallAndDist(filter.getInvestors(), filter.getFunds(),
              filter.getEndDate())
          .getResults();
    }
    return lastRVCashflows;
  }

  public CashflowDistributionStatsDto getCashflowDistributionStatsDto(CashflowReportingFilterDto filter,
      List<CapitalCallAndDist> lastRVCashflows, double euroRate, Map<String, Double> lastFxRates) {
    Fund fund;
    double euroRateCoeff;
    Currency currency;
    Double investedAmountInEur;
    CashflowDistributionStatsDto RVCashflowStat = new CashflowDistributionStatsDto(
        InvestorCashflowTypeEnum.RESIDUAL_VALUE.toString());
    for (CapitalCallAndDist capitalCallAndDist : lastRVCashflows) {
      fund = capitalCallAndDist.getFund();
      currency = fund.getCurrency();
      euroRateCoeff = euroRate / lastFxRates.get(currency.getName());
      investedAmountInEur = capitalCallAndDist.getAmount() * euroRateCoeff;
      RVCashflowStat.addAmount(investedAmountInEur);
      CashflowDistributionStatsDto residualValueCashflowStat = new CashflowDistributionStatsDto(
          capitalCallAndDist.getTypeCashflow().getCode());
      if (!RVCashflowStat.getNodes().contains(residualValueCashflowStat)) {
        residualValueCashflowStat.setAmount(investedAmountInEur);
        RVCashflowStat.getNodes().add(residualValueCashflowStat);
      } else {
        Integer subIndex = RVCashflowStat.getNodes().indexOf(residualValueCashflowStat);
        RVCashflowStat.getNodes().get(subIndex).addAmount(investedAmountInEur);
      }
    }
    return RVCashflowStat;
  }

  public List<CapitalCallAndDist> getCapitalCallAndDists(CashflowReportingFilterDto filter) {
    CapitalCallAndDistFilter capitalCallAndDistFilter = new CapitalCallAndDistFilter();
    capitalCallAndDistFilter.setStartDate(filter.getStartDate());
    capitalCallAndDistFilter.setEndDate(filter.getEndDate());
    capitalCallAndDistFilter.setLastResidualValue(false);
    List<CapitalCallAndDist> capitalCallsDistributions = (List<CapitalCallAndDist>) capitalCallAndDistRepository
        .findCapitalCallAndDistCustom(capitalCallAndDistFilter, filter.getInvestors(),
            filter.getFunds(),
            new ArrayList<>(), "", null, false)
        .getResults();
    return capitalCallsDistributions;
  }

}
