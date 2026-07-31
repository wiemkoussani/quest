package com.africinvest.erp.controller.position;

import com.africinvest.erp.dto.fund.FundCashflowDto;
import com.africinvest.erp.dto.position.PositionDto;
import com.africinvest.erp.service.position.IPositionCalculationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/position/calculation")
public class PositionCalculationController {

  private final IPositionCalculationService positionCalculationService;

  @PostMapping()
  public ResponseEntity<PositionDto> calculatePositionByCashflow(
      @RequestBody(required = true) FundCashflowDto fundCashflowDto) {
    return new ResponseEntity<>(positionCalculationService.calculatePositionByCashflow(fundCashflowDto), HttpStatus.OK);
  }
}
