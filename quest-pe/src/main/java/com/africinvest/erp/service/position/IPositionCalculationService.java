package com.africinvest.erp.service.position;

import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.dto.fund.FundCashflowDto;
import com.africinvest.erp.dto.position.PositionDto;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface IPositionCalculationService {

  @Transactional
  PositionDto calculatePositionByCashflow(FundCashflowDto fundCashflowDto);

  @Transactional
  void reCalculatePositionsAfterCashflowChange(Long cashflowId, Long fundId, Long companyId);

  PositionDto findPositionByLastFundCashflowBeforeDate(FundCashflowDto fundCashflowDto);

  PositionDto findRecalculatedPositionByLastFundCashflowBeforeDate(FundCashflowDto fundCashflowDto);

  FundCashflowDto getOldSavedCashflow(FundCashflowDto fundCashflowDto);

  boolean isCashflowDateUpdated(FundCashflowDto fundCashflowDto, FundCashflowDto dbfundCashflow);

  PositionDto findRecalculatedPositionByLastFundCashflowBeforeDateAndInstrument(FundCashflowDto fundCashflowDto);

  PositionDto recalculatePositionByCashflowList (List<FundCashflow> fundCashflows);
}
