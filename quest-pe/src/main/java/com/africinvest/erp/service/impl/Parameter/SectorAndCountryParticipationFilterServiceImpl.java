package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.fund.PartialCashflow;
import com.africinvest.erp.dto.commons.EntityParticipationOverallSimulationDto;
import com.africinvest.erp.dto.fund.PortfolioPerformanceSimulationIRR;
import com.africinvest.erp.dto.parameter.SectorParticipationTree;
import com.africinvest.erp.dto.reporting.ReportingDistributionDto;
import com.africinvest.erp.dto.reporting.ReportingFilterDto;
import com.africinvest.erp.enumerations.DataFetchModeEnum;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.service.Deal.IDealFilterService;
import com.africinvest.erp.service.portfolio.IPortfolioPerformanceSimulator;
import com.africinvest.erp.service.Parameter.ISectorAndCountryParticipationFilterService;
import com.africinvest.erp.service.Parameter.ISectorParticipationService;
import com.africinvest.erp.service.Reporting.ReportingMapInitService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class SectorAndCountryParticipationFilterServiceImpl implements
    ISectorAndCountryParticipationFilterService {
  private final IPortfolioPerformanceSimulator portfolioSimulator;

  private final ReportingMapInitService reportingMapInitService;

  private final ISectorParticipationService sectorParticipationService;
  private final IDealFilterService dealFilterService;

  @Override
  @Transactional
  public List<ReportingDistributionDto> getFilteredSectorsCalculation(ReportingFilterDto filter) {
    List<Deal> deals = dealFilterService.getFilteredDeals(filter);
    List<FundCashflow> totalFundCashflows = new ArrayList<>();
    for (Deal deal : deals) {
      Set<FundCashflow> fundCashflows = reportingMapInitService.getFundCashflowsMap()
          .get(deal.getId());
      if (fundCashflows != null) {
        totalFundCashflows.addAll(fundCashflows);
      }
    }
    if (!totalFundCashflows.isEmpty()) {
      SectorParticipationTree sectorParticipationTree = sectorParticipationService.constructSectorParticipationTree(
          totalFundCashflows, true);
      return new ArrayList<>(sectorParticipationTree.getSectorParticipationTreeMap().values());
    } else {
      return new ArrayList<>();
    }
  }


  @Override
  @Transactional
  public List<EntityParticipationOverallSimulationDto> getFilteredSectorsIRRCalculation(
      ReportingFilterDto filter)
      throws IllegalStatementException {
    List<Deal> deals = dealFilterService.getFilteredDeals(filter);
    return sectorParticipationService.constructSectorParticipationIRRTree(
        deals);
  }

  @Override
  @Transactional
  public List<PartialCashflow> getPartialCashflowsPerDeal(Deal deal)
      throws IllegalStatementException {
    PortfolioPerformanceSimulationIRR performanceIRR = portfolioSimulator.simulatePortfolioPerformance(
        deal,
        new Date(), 1, DataFetchModeEnum.EXISTING_DATA);
    return performanceIRR.getAllPartialCashflows();
  }

}
