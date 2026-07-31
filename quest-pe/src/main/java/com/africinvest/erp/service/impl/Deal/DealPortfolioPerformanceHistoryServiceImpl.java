package com.africinvest.erp.service.impl.Deal;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.DealPortfolioPerformanceHistory;
import com.africinvest.erp.domain.deal.PortfolioPerformanceSimulation;
import com.africinvest.erp.dto.deal.DealPortfolioWithPerformanceSimulationDto;
import com.africinvest.erp.enumerations.DealStatusEnum;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.repository.deal.DealPortfolioPerformanceHistoryRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.service.Deal.IDealPortfolioPerformanceHistoryService;
import com.africinvest.erp.service.Fund.IFundPerformanceSimulator;
import com.africinvest.erp.service.Fund.IFundPortfolioService;
import com.africinvest.erp.service.impl.Fund.DealPortfolioPerformanceHistoryUpdateTask;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DealPortfolioPerformanceHistoryServiceImpl implements
    IDealPortfolioPerformanceHistoryService {

  public static final int DEAL_PERFORMANCE_UPDATE_INTERVAL = 5;
  private final IFundPortfolioService fundPortfolioService;
  private final DealPortfolioPerformanceHistoryRepository performanceHistoryRepository;
  private final DealRepository dealRepository;
  private final IFundPerformanceSimulator fundPerformanceSimulator;
  private final boolean generateTableNamingFiles = Boolean.parseBoolean(
      System.getProperty("database.generateTableNamingFiles.enabled", String.valueOf(false)));
  private boolean UPDATE_PORTFOLIOS = true;

  @PostConstruct
  void startDealPortfolioPerformanceHistoryUpdateTask() {
    if (generateTableNamingFiles) {
      return;
    }
    if (UPDATE_PORTFOLIOS) {
      ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
//    @Scheduled
      executor.scheduleAtFixedRate(new DealPortfolioPerformanceHistoryUpdateTask(this), 0, DEAL_PERFORMANCE_UPDATE_INTERVAL,
          TimeUnit.MINUTES);
    }
  }

  @Transactional
  @Override
  public List<DealPortfolioPerformanceHistory> generateAndSaveAllDealPortfolioPerformanceHistories() {
    performanceHistoryRepository.deleteAll();
    List<Deal> deals = dealRepository.findAllInPortfolioEager(DealStatusEnum.IN_PORTFOLIO);
    List<DealPortfolioPerformanceHistory> result = null;

    try {
      result = fundPortfolioService.calculateDealPortfolio(deals, 1, null, deal -> {
            DealPortfolioWithPerformanceSimulationDto portfolio = new DealPortfolioWithPerformanceSimulationDto();
            portfolio.setId(deal.getId());
            return portfolio;
          }).getResults()
          .stream()
          .map(value -> toDealPortfolioPerformanceHistory(value, deals))
          .collect(Collectors.toList());
      result = performanceHistoryRepository.saveAll(result);
    } catch (IllegalStatementException e) {
      throw new RuntimeException(e);
    }

    return result;
  }

  private DealPortfolioPerformanceHistory toDealPortfolioPerformanceHistory(
      DealPortfolioWithPerformanceSimulationDto performanceSimulationDto, List<Deal> deals) {
    DealPortfolioPerformanceHistory dealPortfolioPerformanceHistory = new DealPortfolioPerformanceHistory();
    PortfolioPerformanceSimulation simulation = performanceSimulationDto.getPortfolioSimulation();
    dealPortfolioPerformanceHistory.setId(performanceSimulationDto.getId());
    dealPortfolioPerformanceHistory.setFirstInvestmentDate(simulation.getFirstInvestmentDate());
    dealPortfolioPerformanceHistory.setLastDivestmentValoDate(
        simulation.getLastDivestmentValoDate());
    dealPortfolioPerformanceHistory.setLastDivestmentDate(simulation.getLastDivestmentDate());
    dealPortfolioPerformanceHistory.setInvestedInEquity(simulation.getInvestedInEquity());
    dealPortfolioPerformanceHistory.setInvestedInDebt(simulation.getInvestedInDebt());
    dealPortfolioPerformanceHistory.setInvestedInEquityCatalog(simulation.getInvestedInEquityCatalog());
    dealPortfolioPerformanceHistory.setInvestedInDebtCatalog(simulation.getInvestedInDebtCatalog());
    dealPortfolioPerformanceHistory.setInvestedInEquityHorsCatalog(simulation.getInvestedInEquityHorsCatalog());
    dealPortfolioPerformanceHistory.setInvestedInDebtHorsCatalog(simulation.getInvestedInDebtHorsCatalog());
    dealPortfolioPerformanceHistory.setInvestedInEquityFree(simulation.getInvestedInEquityFree());
    dealPortfolioPerformanceHistory.setInvestedInDebtFree(simulation.getInvestedInDebtFree());
    dealPortfolioPerformanceHistory.setTotalInvested(simulation.getTotalInvested());
    dealPortfolioPerformanceHistory.setHeld(
        Double.valueOf(String.valueOf(simulation.getHeld())));
    dealPortfolioPerformanceHistory.setDivested(
        Double.valueOf(String.valueOf(simulation.getDivested())));
    dealPortfolioPerformanceHistory.setCostOfExited(simulation.getCostOfExited());
    dealPortfolioPerformanceHistory.setDividendsAndInterests(simulation.getDividendsAndInterests());
    dealPortfolioPerformanceHistory.setRealizedProceeds(simulation.getRealizedProceeds());
    dealPortfolioPerformanceHistory.setCapitalGain(simulation.getCapitalGain());
    dealPortfolioPerformanceHistory.setCostMultiple(
        Double.valueOf(String.valueOf(simulation.getCostMultiple())));
    dealPortfolioPerformanceHistory.setGrossIrr(simulation.getGrossIrr());
    dealPortfolioPerformanceHistory.setCostOfUnrealized(simulation.getCostOfUnrealized());
    dealPortfolioPerformanceHistory.setUnrealizedDividendsAndInterests(
        simulation.getUnrealizedDividendsAndInterests());
    dealPortfolioPerformanceHistory.setFmv(simulation.getFmv());
    dealPortfolioPerformanceHistory.setUnrealizedCapitalGain(simulation.getUnrealizedCapitalGain());
    dealPortfolioPerformanceHistory.setUnrealizedCostMultiple(
        Double.valueOf(String.valueOf(simulation.getUnrealizedCostMultiple())));
    dealPortfolioPerformanceHistory.setUnrealizedGrossIrr(simulation.getUnrealizedGrossIrr());
    dealPortfolioPerformanceHistory.setOverallCapitalGain(simulation.getOverallCapitalGain());
    dealPortfolioPerformanceHistory.setOverallCostMultiple(

        Double.valueOf(String.valueOf(simulation.getOverallCostMultiple())));
    dealPortfolioPerformanceHistory.setOverallGrossIrr(simulation.getOverallGrossIrr());
    deals.forEach(deal -> {
      if (deal.getId().equals(dealPortfolioPerformanceHistory.getId())) {
        dealPortfolioPerformanceHistory.setDeal(deal);
      }
    });

    return dealPortfolioPerformanceHistory;
  }
}
