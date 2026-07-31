package com.africinvest.erp.service.position;

import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.dto.fund.FundCashflowDto;
import com.africinvest.erp.dto.position.PositionDto;
import com.africinvest.erp.dto.position.PositionModelDTO;
import org.springframework.transaction.annotation.Transactional;

public interface IPositionService {

  boolean isPositionActive();

  PositionDto getGlobalPosition(Long dealId);

  PositionModelDTO getGlobalPositionDTO(Long dealId);

  PositionDto getCashflowInitialPosition(FundCashflowDto fundCashflowDto);

  PositionDto getCashflowInstrumentPosition(FundCashflowDto fundCashflowDto);

  PositionDto getCashflowPositionById(Long cashflowId);

  PositionDto getCashflowPosition(FundCashflowDto fundCashflowDto);

  void saveCashflowPosition(PositionDto positionDto, FundCashflow cashflow);

  boolean positionExists(Long positionId);

  void deletePosition(Long positionId);

}
