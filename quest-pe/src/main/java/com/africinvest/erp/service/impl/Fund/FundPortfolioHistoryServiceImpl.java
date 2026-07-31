package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.converters.mappers.PortfolioMapper;
import com.africinvest.erp.domain.deal.PortfolioHistory;
import com.africinvest.erp.domain.deal.PortfolioPerformanceSimulationHistory;
import com.africinvest.erp.dto.deal.PortfolioHistoryDto;
import com.africinvest.erp.dto.deal.PortfolioHistoryUpdateDto;
import com.africinvest.erp.dto.deal.PortfolioPerformanceSimulationHistoryDto;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.PortfolioHistoryRepository;
import com.africinvest.erp.repository.deal.PortfolioPerformanceSimulationHistoryRepository;
import com.africinvest.erp.service.Fund.IFundPortfolioHistoryService;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FundPortfolioHistoryServiceImpl implements IFundPortfolioHistoryService {

  private final PortfolioMapper portfolioMapper;
  private final PortfolioPerformanceSimulationHistoryRepository portfolioPerformanceSimulationHistoryRepository;
  private final PortfolioHistoryRepository portfolioHistoryRepository;
  private final DealRepository dealRepository;

  @Override
  public PortfolioHistoryDto updatePortfolioHistory(PortfolioHistoryUpdateDto historyDto) {
    if (historyDto.getDeletedSimulationsId() != null) {
      portfolioPerformanceSimulationHistoryRepository.deleteAllById(
          historyDto.getDeletedSimulationsId());
    }
    return savePortfolioHistory(historyDto.getPortfolioHistory());
  }

  @Override
  public List<PortfolioPerformanceSimulationHistoryDto> getPortfolioHitory(Long dealId) {
    return portfolioPerformanceSimulationHistoryRepository.findByPortfolioHistoryId(dealId).stream()
        .map(
            portfolioMapper::portfolioPerformanceSimulationHistoryToPortfolioPerformanceSimulationHistoryDto)
        .collect(Collectors.toList());
  }

  @Override
  public void removePerformanceHistory(Long simulationHistoryId) {
    portfolioPerformanceSimulationHistoryRepository.deleteById(simulationHistoryId);
  }

  @Override
  public PortfolioHistoryDto getPortfolioHistory(Long dealId) {
    return portfolioMapper.portfolioHistoryToPortfolioHistoryDto(
        portfolioHistoryRepository.findByDealId(dealId).orElse(new PortfolioHistory()));
  }

  @Override
  public Boolean checkPortfolioHistoryDateExistence(Date calculationDate, Long portfolioHistoryId) {
    return
        portfolioPerformanceSimulationHistoryRepository.countByCalculationDateAndPortfolioHistoryId(
            calculationDate, portfolioHistoryId) > 0;
  }

  @Transactional
  public PortfolioHistoryDto savePortfolioHistory(PortfolioHistoryDto historyDto) {
    PortfolioHistory portfolioHistory = portfolioMapper.portfolioHistoryDtoToPortfolioHistory(
        historyDto);
    portfolioHistory.setDeal(dealRepository.findById(historyDto.getDeal().getId()).orElse(null));
    portfolioHistory = portfolioHistoryRepository.save(portfolioHistory);
    portfolioHistory.getSimulationsHistory().clear();
    if (!historyDto.getSimulationsHistory().isEmpty()) {
      List<PortfolioPerformanceSimulationHistory> historyList = new ArrayList<>();
      historyList.addAll(historyDto.getSimulationsHistory().stream()
          .map(
              this.portfolioMapper::portfolioPerformanceSimulationHistoryDtoToPortfolioPerformanceSimulationHistory)
          .collect(Collectors.toList()));
      PortfolioHistory finalPortfolioHistory = portfolioHistory;
      historyList.stream().forEach(history -> history.setPortfolioHistory(finalPortfolioHistory));
      portfolioPerformanceSimulationHistoryRepository.saveAll(historyList);
      portfolioHistory.setSimulationsHistory(
          Lists.newArrayList(portfolioPerformanceSimulationHistoryRepository.saveAll(historyList)));
    }

    return portfolioMapper.portfolioHistoryToPortfolioHistoryDto(
        portfolioHistoryRepository.save(portfolioHistory));
  }
}
