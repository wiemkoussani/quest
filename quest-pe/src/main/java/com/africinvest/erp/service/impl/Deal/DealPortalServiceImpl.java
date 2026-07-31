package com.africinvest.erp.service.impl.Deal;

import com.africinvest.erp.converters.mappers.DealOverviewMapper;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.PortfolioPerformanceSimulation;
import com.africinvest.erp.dto.deal.BasicDealDetailsDto;
import com.africinvest.erp.dto.deal.DealDetailsDto;
import com.africinvest.erp.enumerations.DataFetchModeEnum;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.service.Deal.IDealPortalService;
import com.africinvest.erp.service.portfolio.IPortfolioPerformanceSimulator;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
@EnableAsync
@RequiredArgsConstructor
public class DealPortalServiceImpl implements IDealPortalService {

  private final DealOverviewMapper dealOverviewMapper;

  private final DealRepository dealRepository;

  private final IPortfolioPerformanceSimulator portfolioPerformanceSimulator;


  @Override
  @Transactional
  public BasicDealDetailsDto getPortalMainDealDetails(Long dealId) throws DealNotFoundException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal == null) {
      throw new DealNotFoundException();
    }
    return dealOverviewMapper.dealToBasicDealDetailsDto(deal);
  }

  @Override
  public DealDetailsDto getPortalDealDetails(Long id) throws DealNotFoundException {
    Deal deal = dealRepository.findById(id).orElse(null);
    if (deal == null) {
      throw new DealNotFoundException();
    }

    DealDetailsDto dealDetails = dealOverviewMapper.dealToDealDetailsDto(deal);

    // Set Requested Status
    Long dealId;
    if (deal.getCurrentFollowOnDeal() != null) {
      dealId = deal.getCurrentFollowOnDeal().getId();
    } else {
      dealId = deal.getId();
    }
    return dealDetails;
  }

  @Override
  @Transactional
  public PortfolioPerformanceSimulation getDealPerformanceSimulation(Long dealId,
                                                                     Date calculationDate, int fcy)
      throws IllegalStatementException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    return portfolioPerformanceSimulator.simulatePortfolioPerformance(deal, calculationDate,
        fcy,
        DataFetchModeEnum.DB).getPortfolioPerformance();
  }
}
