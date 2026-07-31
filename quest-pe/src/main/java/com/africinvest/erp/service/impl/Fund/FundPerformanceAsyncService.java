package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.converters.mappers.FundMapper;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundPerformanceUsefulCollectionsWrapper;
import com.africinvest.erp.domain.fund.PartialCashflow;
import com.africinvest.erp.dto.fund.FundGridDto;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.service.Fund.IFundPerformanceSimulator;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Vector;
import java.util.concurrent.CompletableFuture;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FundPerformanceAsyncService {

  private final IFundPerformanceSimulator fundSimulator;
  private final FundRepository fundRepository;
  private final FundMapper fundMapper;
  private final DealRepository dealRepository;

  @Async("fundPerformanceExecutor")
  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public CompletableFuture<FundGridDto> calculateFundPerformanceAsync(
      List<Fund> funds,
      Long fundId,
      Date calculationDate,
      List<Long> dealIds,
      FundPerformanceUsefulCollectionsWrapper wrapper,
      int fundIndex,
      PartialCashflow investorCashflow) {

    try {
      Fund fund = fundRepository.findById(fundId).orElse(null);
      if (fund == null) {
        return CompletableFuture.completedFuture(null);
      }

      List<Deal> deals = (List<Deal>) dealRepository.findAllById(dealIds);
      Vector<FundGridDto> fundsDto = new Vector<>(Collections.nCopies(funds.size(), null));
      FundGridDto result = fundSimulator.simulateFundPerformanceGrid(
          calculationDate,
          wrapper,
          fundsDto,
          fund,
          fundIndex,
          deals
      );

      return CompletableFuture.completedFuture(result);
    } catch (Exception e) {
      return CompletableFuture.failedFuture(e);
    }
  }
}
