package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.PortfolioPerformanceSimulation;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.dto.cashflow.OperationTypeCashflowsDto;
import com.africinvest.erp.dto.deliverables.MetricsPerYearDto;
import com.africinvest.erp.dto.fund.ReportingMetrics;
import com.africinvest.erp.dto.parameter.CountryParticipationTree;
import com.africinvest.erp.dto.parameter.SectorParticipationTree;
import com.africinvest.erp.dto.reporting.ReportingDistributionDto;
import com.africinvest.erp.dto.reporting.ReportingFilterDto;
import com.africinvest.erp.dto.reporting.StatPerYearDto;
import com.africinvest.erp.enumerations.DataFetchModeEnum;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.service.Deal.IDealFilterService;
import com.africinvest.erp.service.portfolio.IPortfolioPerformanceSimulator;
import com.africinvest.erp.service.Parameter.*;
import com.africinvest.erp.service.Reporting.ReportingMapInitService;
import com.africinvest.utils.formatters.NumericFormatter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ReportingMetricsServiceImpl implements IReportingMetricsService {

  private final IPortfolioPerformanceSimulator portfolioSimulator;

  private final CompanyRepository companyRepository;

  private final IForexService forexService;

  private final ReportingMapInitService reportingMapInitService;

  private final ParameterMapper parameterMapper;

  private final ICountryParticipationService countryParticipationService;

  private final IReportingDistributionService reportingDistributionService;

  private final ISectorParticipationService sectorParticipationService;
  private final IDealFilterService dealFilterService;


  @Override
  @Transactional
  public ReportingMetrics getFilteredReportingMetrics(ReportingFilterDto filter)
      throws IllegalStatementException {
    List<Deal> deals = dealFilterService.getFilteredDeals(filter);
    return getMetrics(deals);
  }

  @Transactional
  ReportingMetrics getMetrics(List<Deal> deals) throws IllegalStatementException {
    double euroRateCoeff;
    Map<String, Double> lastFxRates = forexService.getRecentRates(new Date());
    double euroRate = lastFxRates.get("EUR");

    PortfolioPerformanceSimulation overallPerformance = new PortfolioPerformanceSimulation();
    for (Deal deal : deals) {
      PortfolioPerformanceSimulation performance = portfolioSimulator
          .simulatePortfolioPerformance(deal, new Date(), 1, DataFetchModeEnum.EXISTING_DATA)
          .getPortfolioPerformance();
      euroRateCoeff = euroRate / lastFxRates.get(performance.getFundCurrency().getName());
      overallPerformance.setTotalInvested(
          overallPerformance.getTotalInvested() + performance.getTotalInvested() * euroRateCoeff);
      overallPerformance.setCostOfExited(
          overallPerformance.getCostOfExited() + performance.getCostOfExited() * euroRateCoeff);
      overallPerformance
          .setUnrealizedDividendsAndInterests(
              overallPerformance.getUnrealizedDividendsAndInterests()
                  + performance.getUnrealizedDividendsAndInterests() * euroRateCoeff);
      overallPerformance.setUnrealizedDividendsAndInterests(
          overallPerformance.getDividendsAndInterests()
              + performance.getDividendsAndInterests() * euroRateCoeff);

      overallPerformance.setUnrealizedCostMultiple(NumericFormatter.formatMultipleFloat(
          ((overallPerformance.getRealizedProceeds()
              + overallPerformance.getDividendsAndInterests())
              / overallPerformance.getCostOfExited())));

      overallPerformance.setRealizedProceeds(overallPerformance.getRealizedProceeds()
          + (performance.getRealizedProceeds() + performance.getDividendsAndInterests()
          + performance.getUnrealizedDividendsAndInterests()) * euroRateCoeff);
      overallPerformance.setFmv(overallPerformance.getFmv() + performance.getFmv() * euroRateCoeff);
    }
    overallPerformance.setOverallCostMultiple(
        NumericFormatter.formatMultipleFloat(
            ((overallPerformance.getUnrealizedDividendsAndInterests()
                + overallPerformance.getDividendsAndInterests() + overallPerformance.getFmv()
                + overallPerformance.getRealizedProceeds())
                / overallPerformance.getTotalInvested())));
    overallPerformance
        .setOverallCapitalGain(
            ((overallPerformance.getRealizedProceeds() + overallPerformance.getFmv())
                - overallPerformance.getTotalInvested()));

    ReportingMetrics metrics = new ReportingMetrics(overallPerformance);
    Integer currentCompaniesNumber = companyRepository.countInPortfolioCompanies();
    Long exitedCompaniesNumber = companyRepository.countExitedAndPartiallyExitedPortfolioCompanies();
    metrics.setCurrentCompaniesNumber(currentCompaniesNumber);
    metrics.setExitedCompaniesNumber(exitedCompaniesNumber);
    metrics.setCompaniesNumber(currentCompaniesNumber + exitedCompaniesNumber);

    return metrics;
  }

  @Override
  @Transactional
  public List<MetricsPerYearDto> getFilteredSectorsPerYearCalculation(ReportingFilterDto filter) {
    List<Deal> deals = dealFilterService.getFilteredDeals(filter);
    HashMap<Integer, List<FundCashflow>> cashflowsPerYear = new HashMap<>();
    HashMap<Integer, List<ReportingDistributionDto>> sectorDistributionPerYear = new HashMap<>();
    Integer year = Calendar.getInstance().get(Calendar.YEAR);
    for (int i = year; i > (year - 5); i--) {
      cashflowsPerYear.put(i, new ArrayList<>());
    }
    for (Deal deal : deals) {
      Set<FundCashflow> fundCashflows = reportingMapInitService.getFundCashflowsMap()
          .get(deal.getId());
      if (fundCashflows != null) {
        for (FundCashflow fundCashflow : fundCashflows) {
          Calendar calendar = Calendar.getInstance();
          calendar.setTime(fundCashflow.getDate());
          if (calendar.get(Calendar.YEAR) <= year) {
            Integer initialYear = (year - calendar.get(Calendar.YEAR)) >= 5 ? (year - 4)
                : calendar.get(Calendar.YEAR);
            for (int i = initialYear; i <= year; i++) {
              List<FundCashflow> cashflowsByYear = cashflowsPerYear.get(i);
              cashflowsByYear.add(fundCashflow);
              cashflowsPerYear.put(i, cashflowsByYear);
            }
          }
        }
      }
    }
    for (Map.Entry<Integer, List<FundCashflow>> entry : cashflowsPerYear.entrySet()) {
      SectorParticipationTree sectorParticipationTree = sectorParticipationService.constructSectorParticipationTree(
          entry.getValue(), true);
      if (sectorParticipationTree != null) {
        sectorDistributionPerYear.put(entry.getKey(),
            new ArrayList<>(sectorParticipationTree.getSectorParticipationTreeMap().values()));
      }
    }
    Map<Integer, List<ReportingDistributionDto>> orderedMap = new TreeMap<>(
        sectorDistributionPerYear);
    return generateSectorMetricsPerYear(orderedMap);
  }

  @Transactional
  List<MetricsPerYearDto> generateSectorMetricsPerYear(
      Map<Integer, List<ReportingDistributionDto>> sectorDistributionPerYear) {
    List<MetricsPerYearDto> sectorsMetrics = new ArrayList<>();
    for (Map.Entry<Integer, List<ReportingDistributionDto>> entry : sectorDistributionPerYear.entrySet()) {
      for (ReportingDistributionDto reportingDistributionDto : entry.getValue()) {
        MetricsPerYearDto sectorMetrics = new MetricsPerYearDto(reportingDistributionDto.getName());
        if (!sectorsMetrics.contains(sectorMetrics)) {
          MetricsPerYearDto sectorStats = new MetricsPerYearDto(entry.getKey(),
              reportingDistributionDto);
          sectorsMetrics.add(sectorStats);
        } else {
          Integer index = sectorsMetrics.indexOf(sectorMetrics);
          sectorsMetrics.get(index).getStatsPerYear()
              .add(new StatPerYearDto(entry.getKey(), reportingDistributionDto));
        }
      }
    }
    return sectorsMetrics;
  }

  @Override
  @Transactional
  public List<MetricsPerYearDto> getFilteredCountriesPerYearCalculation(ReportingFilterDto filter) {
    List<Deal> deals = dealFilterService.getFilteredDeals(filter);
    HashMap<Integer, List<FundCashflow>> cashflowsPerYear = new HashMap<>();
    HashMap<Integer, List<ReportingDistributionDto>> countryDistributionPerYear = new HashMap<>();
    Integer year = Calendar.getInstance().get(Calendar.YEAR);
    for (int i = year; i > (year - 5); i--) {
      cashflowsPerYear.put(i, new ArrayList<>());
    }
    for (Deal deal : deals) {
      Set<FundCashflow> fundCashflows = reportingMapInitService.getFundCashflowsMap()
          .get(deal.getId());
      if (fundCashflows != null) {
        for (FundCashflow fundCashflow : fundCashflows) {
          Calendar calendar = Calendar.getInstance();
          calendar.setTime(fundCashflow.getDate());
          if (calendar.get(Calendar.YEAR) <= year) {
            Integer initialYear = (year - calendar.get(Calendar.YEAR)) >= 5 ? (year - 4)
                : calendar.get(Calendar.YEAR);
            for (int i = initialYear; i <= year; i++) {
              List<FundCashflow> cashflowsByYear = cashflowsPerYear.get(i);
              cashflowsByYear.add(fundCashflow);
              cashflowsPerYear.put(i, cashflowsByYear);
            }
          }
        }
      }
    }
    for (Map.Entry<Integer, List<FundCashflow>> entry : cashflowsPerYear.entrySet()) {
      CountryParticipationTree countryParticipationTree = countryParticipationService.constructCountryParticipationTree(
          entry.getValue(), true);
      if (countryParticipationTree != null) {
        countryDistributionPerYear.put(entry.getKey(),
            new ArrayList<>(countryParticipationTree.getCountryParticipationTreeMap().values()));
      }
    }
    Map<Integer, List<ReportingDistributionDto>> orderedMap = new TreeMap<>(
        countryDistributionPerYear);
    return generateCountryMetricsPerYear(orderedMap);
  }

  @Transactional
  List<MetricsPerYearDto> generateCountryMetricsPerYear(
      Map<Integer, List<ReportingDistributionDto>> countryDistributionPerYear) {
    List<MetricsPerYearDto> countriesMetrics = new ArrayList<>();
    for (Map.Entry<Integer, List<ReportingDistributionDto>> entry : countryDistributionPerYear.entrySet()) {
      for (ReportingDistributionDto countryPercentageDto : entry.getValue()) {
        MetricsPerYearDto countryMetrics = new MetricsPerYearDto(countryPercentageDto.getName());
        if (!countriesMetrics.contains(countryMetrics)) {
          MetricsPerYearDto countryStats = new MetricsPerYearDto(entry.getKey(),
              countryPercentageDto);
          countriesMetrics.add(countryStats);
        } else {
          Integer index = countriesMetrics.indexOf(countryMetrics);
          countriesMetrics.get(index).getStatsPerYear()
              .add(new StatPerYearDto(entry.getKey(), countryPercentageDto));
        }
      }
    }
    return countriesMetrics;
  }

  @Override
  @Transactional
  public List<MetricsPerYearDto> getOperationTypeStatsPerYear(ReportingFilterDto filter) {
    HashMap<Integer, List<OperationTypeCashflowsDto>> operationTypePerYear = new HashMap<>();
    HashMap<Integer, List<ReportingDistributionDto>> operationTypeDistributionPerYear = new HashMap<>();
    Integer year = Calendar.getInstance().get(Calendar.YEAR);
    for (int i = year; i > (year - 5); i--) {
      operationTypePerYear.put(i, new ArrayList<>());
    }
    List<Deal> deals = dealFilterService.getFilteredDeals(filter);
    for (Deal deal : deals) {
      if (deal.getOperationType() != null && deal.getOperationType().isActive()) {
        Set<FundCashflow> cashflowsByDeal = reportingMapInitService.getFundCashflowsMap()
            .get(deal.getId());
        if (cashflowsByDeal != null) {
          for (FundCashflow fundCashflow : cashflowsByDeal) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(fundCashflow.getDate());
            if (calendar.get(Calendar.YEAR) <= year) {
              Integer initialYear = (year - calendar.get(Calendar.YEAR)) >= 5 ? (year - 4)
                  : calendar.get(Calendar.YEAR);
              for (int i = initialYear; i <= year; i++) {
                OperationTypeCashflowsDto operationTypeCashflowDto = new OperationTypeCashflowsDto(
                    parameterMapper.parameterToParameterDto(deal.getOperationType()));
                List<OperationTypeCashflowsDto> operationTypeCashflows = operationTypePerYear.get(
                    i);
                if (operationTypeCashflows.contains(operationTypeCashflowDto)) {
                  Integer index = operationTypeCashflows.indexOf(operationTypeCashflowDto);
                  List<FundCashflow> cashflows = operationTypeCashflows.get(index)
                      .getFundCashflows();
                  cashflows.add(fundCashflow);
                } else {
                  operationTypeCashflowDto.getFundCashflows().add(fundCashflow);
                  operationTypeCashflows.add(operationTypeCashflowDto);
                }
                operationTypePerYear.put(i, operationTypeCashflows);
              }
            }
          }
        }
      }
    }
    for (Map.Entry<Integer, List<OperationTypeCashflowsDto>> entry : operationTypePerYear.entrySet()) {//REPORTING DIST
      List<ReportingDistributionDto> operationTypeStats = reportingDistributionService.calculateStatPerOperationType(
          entry.getValue());
      operationTypeDistributionPerYear.put(entry.getKey(), operationTypeStats);
    }
    Map<Integer, List<ReportingDistributionDto>> orderedMap = new TreeMap<>(
        operationTypeDistributionPerYear);
    return generateOperationTypeMetricsPerYear(orderedMap);
  }

  @Transactional
  List<MetricsPerYearDto> generateOperationTypeMetricsPerYear(
      Map<Integer, List<ReportingDistributionDto>> operationTypeDistributionPerYear) {
    List<MetricsPerYearDto> operationTypeMetrics = new ArrayList<>();
    for (Map.Entry<Integer, List<ReportingDistributionDto>> entry : operationTypeDistributionPerYear.entrySet()) {
      for (ReportingDistributionDto operationTypeStatDto : entry.getValue()) {
        MetricsPerYearDto countryMetrics = new MetricsPerYearDto(operationTypeStatDto.getName());
        if (!operationTypeMetrics.contains(countryMetrics)) {
          MetricsPerYearDto countryStats = new MetricsPerYearDto(entry.getKey(),
              operationTypeStatDto);
          operationTypeMetrics.add(countryStats);
        } else {
          Integer index = operationTypeMetrics.indexOf(countryMetrics);
          operationTypeMetrics.get(index).getStatsPerYear()
              .add(new StatPerYearDto(entry.getKey(), operationTypeStatDto));
        }
      }
    }
    return operationTypeMetrics;
  }
}
