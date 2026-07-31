package com.africinvest.erp.controller.positionFieldsConfig;

import com.africinvest.erp.domain.position.Position;
import com.africinvest.erp.dto.cashflow.PositionCalculationFilterDto;
import com.africinvest.erp.dto.fund.FundCashflowDto;
import com.africinvest.erp.dto.position.PositionDto;
import com.africinvest.erp.repository.position.PositionRepository;
import com.africinvest.erp.service.Fund.IFundCashflowService;
import com.africinvest.erp.service.position.IPositionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/position")
public class PositionController {

  private final IPositionService positionService;
  private final IFundCashflowService fundCashflowService;
  private final PositionRepository positionRepository;


  @GetMapping("/global/{dealId}")
  public ResponseEntity<PositionDto> getGlobalPosition(@PathVariable Long dealId) {
    return new ResponseEntity<>(positionService.getGlobalPosition(dealId), HttpStatus.OK);
  }

  @PostMapping("/cashflow/before")
  public ResponseEntity<PositionDto> getCashflowInitialPosition(@RequestBody FundCashflowDto fundCashflowDto) {
    return new ResponseEntity<>(positionService.getCashflowInitialPosition(fundCashflowDto), HttpStatus.OK);
  }
  @PostMapping("instrument/cashflow/before")
  public ResponseEntity<PositionDto> getCashflowInstrumentPosition(@RequestBody FundCashflowDto fundCashflowDto) {
    return new ResponseEntity<>(positionService.getCashflowInstrumentPosition(fundCashflowDto), HttpStatus.OK);
  }

  @PostMapping("/cashflow")
  public ResponseEntity<PositionDto> getCashflowPosition(@RequestBody FundCashflowDto fundCashflowDto) {
    return new ResponseEntity<>(positionService.getCashflowPosition(fundCashflowDto), HttpStatus.OK);
  }

  @GetMapping("/cashflow/{cashflowId}")
  public ResponseEntity<PositionDto> getCashflowPositionById(@PathVariable Long cashflowId) {
    return new ResponseEntity<>(positionService.getCashflowPositionById(cashflowId), HttpStatus.OK);
  }

  @PostMapping("/filter")
    public ResponseEntity<PositionDto> getPositionBasedOnFilter(@RequestBody PositionCalculationFilterDto positionCalculationFilterDto) {
      return new ResponseEntity<>(fundCashflowService.recalculatePositionBasedOnCashflowFilter(positionCalculationFilterDto), HttpStatus.OK);


  }

}
