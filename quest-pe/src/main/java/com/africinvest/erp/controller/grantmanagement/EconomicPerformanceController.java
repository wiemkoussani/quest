package com.africinvest.erp.controller.grantmanagement;

import com.africinvest.erp.dto.grantmanagement.EconomicPerformanceDto;
import com.africinvest.erp.service.grantmanagement.IEconomicPerformanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/grant/grants/economic-performance")
public class EconomicPerformanceController {

  private final IEconomicPerformanceService economicPerformanceService;

  @GetMapping(value = "/{id:^[0-9]*$}")
  public ResponseEntity<EconomicPerformanceDto> getEconomicPerformance(@PathVariable Long id) {
    ResponseEntity<EconomicPerformanceDto> response = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    if (id != null) {

      EconomicPerformanceDto economicPerformanceDto = economicPerformanceService.getEconomicPerformance(id);
      return new ResponseEntity<>(economicPerformanceDto, HttpStatus.OK);

    }
    return response;
  }
}
