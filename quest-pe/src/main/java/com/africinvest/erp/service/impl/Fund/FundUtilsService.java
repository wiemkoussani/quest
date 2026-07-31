package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.converters.mappers.DealCompanyParametersMapper;
import com.africinvest.erp.converters.mappers.DealOverviewMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.PortfolioPerformanceSimulation;
import com.africinvest.erp.domain.fund.FundShareholding;
import com.africinvest.erp.domain.fund.PartialCashflow;
import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.DealPortfolioFilterDto;
import com.africinvest.erp.dto.deal.DealPortfolioWithPerformanceSimulationDto;
import com.africinvest.erp.dto.fund.PortfolioPerformanceSimulationIRR;
import com.africinvest.erp.dto.parameter.OfficeDto;
import com.africinvest.erp.dto.parameter.RegionDto;
import com.africinvest.erp.dto.parameter.SectorDto;
import com.africinvest.erp.enumerations.DataFetchModeEnum;
import com.africinvest.erp.enumerations.FundShareholdingTypeEnum;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.fund.FundShareholdingRepository;
import com.africinvest.erp.service.Parameter.IForexService;
import com.africinvest.erp.service.portfolio.IPortfolioPerformanceSimulator;
import com.africinvest.utils.CalculationUtils;
import com.africinvest.utils.SpecificationUtilsService;
import com.africinvest.utils.comparators.PartialCashflowComparator;
import com.africinvest.utils.formatters.NumericFormatter;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FundUtilsService {

  private final DealRepository dealRepository;
  private final IForexService forexService;
  private final DealOverviewMapper dealOverviewMapper;
  private final DealCompanyParametersMapper dealCompanyParametersMapper;
  private final IPortfolioPerformanceSimulator portfolioSimulator;
  private final FundShareholdingRepository fundShareholdingRepo;

  private final PartialCashflowComparator partialCashflowComparator = new PartialCashflowComparator();
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  private final SpecificationUtilsService specificationUtilsService;


  public ResultListWrapper<Deal> extractDeals(int page, DealPortfolioFilterDto filter,
      int itemsPerPage, boolean investorRelated) {
    int pageSize = itemsPerPage;
    List<Long> funds = new ArrayList<>();
    List<Office> offices = new ArrayList<>();
    for (AfricinvestEntityDto dto : filter.getFund()) {
      funds.add(dto.getId());
    }
    List<Long> africinvestSector = new ArrayList<>();
    for (ParameterDto dto : filter.getAfricinvestSector()) {
      africinvestSector.add(dto.getId());
    }
    List<Long> locationIds = new ArrayList<>();
    for (RegionDto dto : filter.getCountries()) {
      locationIds.add(dto.getId());
    }
    List<Long> locationFilter = specificationUtilsService.getLocationFilter(locationIds);

    List<Long> sectorIds = new ArrayList<>();
    for (SectorDto dto : filter.getSector()) {
      sectorIds.add(dto.getId());
    }
    List<Long> sectorFilter = specificationUtilsService.getSectorFilter(sectorIds);
    for (OfficeDto dto : filter.getOffices()) {
      offices.add(dealCompanyParametersMapper.officeDtoToOffice(dto));
    }
    return investorRelated ?
        dealRepository.findInvestorDealPortfolioCustom(sectorFilter, funds, offices,
            locationFilter, filter.getStartInvestDate(), filter.getEndInvestDate(),
            filter.getStartExitDate(),
            filter.getEndExitDate(), africinvestSector, PageRequest.of(page - 1, pageSize), true) :
        dealRepository.findDealPortfolioCustom(sectorFilter, funds, offices,
            locationFilter, filter.getStartInvestDate(), filter.getEndInvestDate(),
            filter.getStartExitDate(),
            filter.getEndExitDate(), africinvestSector, PageRequest.of(page - 1, pageSize), true);
  }


  public ResultListWrapper<DealPortfolioWithPerformanceSimulationDto> simulatePortfolioDealsPerformance(
      ResultListWrapper<Deal> deals, Date calculationDate, int lfcy)
      throws IllegalStatementException {
    List<PartialCashflow> realizedPartialCashflows = new ArrayList<>();
    List<PartialCashflow> unrealizedPartialCashflows = new ArrayList<>();
    List<PartialCashflow> allPartialCashflows = new ArrayList<>();
    List<DealPortfolioWithPerformanceSimulationDto> dealPortfolioWithPerformanceSimulationDtos = new ArrayList<>();
    for (Deal deal : deals.getResults()) {
      DealPortfolioWithPerformanceSimulationDto dealPortfolio = dealOverviewMapper.dealToDealPortfolioWithPerformanceSimulationDto(
          deal);
      PortfolioPerformanceSimulationIRR simulation = portfolioSimulator.simulatePortfolioPerformance(
          deal,
          calculationDate, lfcy, DataFetchModeEnum.DB);
      PortfolioPerformanceSimulation performance = simulation.getPortfolioPerformance();
      realizedPartialCashflows.addAll(simulation.getPartialCashflows());
      allPartialCashflows.addAll(simulation.getAllPartialCashflows());
      unrealizedPartialCashflows.addAll(simulation.getUnrealizedPartialCashflows());
      dealPortfolio.setPortfolioSimulation(performance);
      dealPortfolioWithPerformanceSimulationDtos.add(dealPortfolio);
    }
    Long count = deals.getCount();
    ResultListWrapper<DealPortfolioWithPerformanceSimulationDto> result = new ResultListWrapper<>(
        count, dealPortfolioWithPerformanceSimulationDtos);
    Map<String, Object> totalsMap = calculateTotalsForPortfolioPerformanceList(
        dealPortfolioWithPerformanceSimulationDtos,
        realizedPartialCashflows, unrealizedPartialCashflows, allPartialCashflows, lfcy,
        calculationDate);
    result.setTotals(totalsMap);
    return result;
  }

  private Map<String, Object> calculateTotalsForPortfolioPerformanceList(
      List<DealPortfolioWithPerformanceSimulationDto> dealPerformanceList,
      List<PartialCashflow> realizedPartialCashflows,
      List<PartialCashflow> unrealizedPartialCashflows,
      List<PartialCashflow> allPartialCashflows,
      int LFcy,
      Date calculationDate
  ) {
    double euroRateCoeff = 1d;
    double totalInvested = 0d;
    double realizedProceeds = 0d;
    double realizedCapitalGain = 0d;
    double overallCapitalGain = 0d;
    double fmv = 0d;
    double investedInEquity = 0d;
    double investedInDebt = 0d;
    double unrealizedCapitalGain = 0d;
    double costOfExited = 0d;
    double realizedDivAndInt = 0d;
    double costOfUnrealized = 0d;
    double unrealizedDivAndInt = 0d;
    PortfolioPerformanceSimulation portfolioPerformanceSimulation = null;
    DealPortfolioWithPerformanceSimulationDto totalObject = new DealPortfolioWithPerformanceSimulationDto();

    boolean isAllDealsHavingSameCurrencyEur = dealPerformanceList.stream().map(
            LFcy == 0 ? DealPortfolioWithPerformanceSimulationDto::getLocalCurrency :
                DealPortfolioWithPerformanceSimulationDto::getForeignCurrency).
        distinct().allMatch(c -> c.getName().equals("EUR"));
    Map<String, Double> lastFxRates = forexService.getRecentRates(calculationDate);
    double euroRate = lastFxRates.get("EUR");
    for (DealPortfolioWithPerformanceSimulationDto deal : dealPerformanceList) {
      if (!isAllDealsHavingSameCurrencyEur) {
        euroRateCoeff = euroRate / lastFxRates.get(LFcy == 0 ? deal.getLocalCurrency().getName() :
            deal.getForeignCurrency().getName());
      }
      portfolioPerformanceSimulation = deal.getPortfolioSimulation();
      totalInvested += portfolioPerformanceSimulation.getTotalInvested() * euroRateCoeff;
      costOfExited += portfolioPerformanceSimulation.getCostOfExited() * euroRateCoeff;
      realizedDivAndInt += portfolioPerformanceSimulation.getDividendsAndInterests();
      realizedProceeds += portfolioPerformanceSimulation.getRealizedProceeds() * euroRateCoeff;
      realizedCapitalGain += portfolioPerformanceSimulation.getCapitalGain() * euroRateCoeff;
      unrealizedDivAndInt +=
          portfolioPerformanceSimulation.getUnrealizedDividendsAndInterests() * euroRateCoeff;
      unrealizedCapitalGain +=
          portfolioPerformanceSimulation.getUnrealizedCapitalGain() * euroRateCoeff;
      overallCapitalGain += portfolioPerformanceSimulation.getOverallCapitalGain() * euroRateCoeff;
      fmv += portfolioPerformanceSimulation.getFmv() * euroRateCoeff;
      costOfUnrealized += portfolioPerformanceSimulation.getCostOfUnrealized() * euroRateCoeff;
      investedInEquity += portfolioPerformanceSimulation.getInvestedInEquity() * euroRateCoeff;
      investedInDebt += portfolioPerformanceSimulation.getInvestedInDebt() * euroRateCoeff;

    }
    float overallCostMultiple = NumericFormatter.formatMultipleFloat(
        (realizedDivAndInt + realizedProceeds + fmv + unrealizedDivAndInt) / totalInvested);
    // sort partial cashflow lists
    Collections.sort(realizedPartialCashflows, partialCashflowComparator);
    // sort partial cashflow lists
    Collections.sort(unrealizedPartialCashflows, partialCashflowComparator);
    // sort all partial cashflow lists
    Collections.sort(allPartialCashflows, partialCashflowComparator);

    allPartialCashflows.forEach(c ->
        System.out.println("%.0f".formatted(c.getAmount()) + "\t" + c.getDate())
    );

    Double grossIrr = CalculationUtils.calculateIRR(realizedPartialCashflows);
    Double unrealizedGrossIrr = CalculationUtils.calculateIRR(unrealizedPartialCashflows);
    Double overallGrossIrr = CalculationUtils.calculateIRR(allPartialCashflows);
    PortfolioPerformanceSimulation portfolioSimulationForTotalObject = totalObject.getPortfolioSimulation();
    portfolioSimulationForTotalObject.setTotalInvested(totalInvested);
    portfolioSimulationForTotalObject.setCostOfExited(costOfExited);
    portfolioSimulationForTotalObject.setDividendsAndInterests(realizedDivAndInt);
    portfolioSimulationForTotalObject.setRealizedProceeds(realizedProceeds);
    portfolioSimulationForTotalObject.setCapitalGain(realizedCapitalGain);
    portfolioSimulationForTotalObject.setUnrealizedCapitalGain(unrealizedCapitalGain);
    portfolioSimulationForTotalObject.setOverallCapitalGain(overallCapitalGain);
    portfolioSimulationForTotalObject.setFmv(fmv);
    portfolioSimulationForTotalObject.setCostOfUnrealized(costOfUnrealized);
    portfolioSimulationForTotalObject.setInvestedInEquity(investedInEquity);
    portfolioSimulationForTotalObject.setInvestedInDebt(investedInDebt);
    portfolioSimulationForTotalObject.setOverallCostMultiple(overallCostMultiple);
    portfolioSimulationForTotalObject.setGrossIrr(grossIrr);
    portfolioSimulationForTotalObject.setUnrealizedGrossIrr(unrealizedGrossIrr);
    portfolioSimulationForTotalObject.setOverallGrossIrr(overallGrossIrr);
    ObjectMapper om = new ObjectMapper();
    return om.convertValue(totalObject, Map.class);
  }

  public List<FundShareholding> findFundShareholdingsAtSpecificRevision(Long fundId,
      Integer revisionId) {
    if (revisionId == null) {
      return fundShareholdingRepo.findByFundIdOrderByCommitmentDesc(fundId);

    } else {

      return fundShareholdingRepo.findFundFundShareholdingAtSpecificRevisionPage(fundId, revisionId);

    }

  }

  public List<Long> findAllShareholdings() {
    return fundShareholdingRepo.findInvestorShareholdingsIdsByType(FundShareholdingTypeEnum.DEBT);
  }

  public List<AfricinvestEntitySummary> findShareholdings() {
    return africinvestEntitySummaryRepository.findInvestorShareholdingsIdsByType();
  }

  public List<FundShareholding> findFundShareholdingsAtSpecificRevisionPage(Long fundId,
      Integer revisionId) {
    if (revisionId == null) {
      return fundShareholdingRepo.findByFundId(fundId);

    } else {

      return fundShareholdingRepo.findFundFundShareholdingAtSpecificRevisionPage(fundId, revisionId);
    }


  }
}
