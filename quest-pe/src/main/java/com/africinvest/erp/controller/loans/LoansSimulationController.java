package com.africinvest.erp.controller.loans;

import com.africinvest.erp.dto.loan.LoanDto;
import com.africinvest.erp.dto.loan.LoanPortionDto;
import com.africinvest.erp.dto.loan.LoanSimulationVariationDto;
import com.africinvest.erp.service.loan.ILoansSimulationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/loans")
public class LoansSimulationController {

  private final ILoansSimulationService loanSimulationService;

  @PostMapping(value = "/simulation")
  public ResponseEntity<List<LoanPortionDto>> simulateLoan(@RequestBody LoanDto loanDto) {
    return new ResponseEntity<>(loanSimulationService.getLoanSimulation(loanDto),
        HttpStatus.OK);
  }

  @PostMapping(value = "/simulate")
  public ResponseEntity<List<LoanPortionDto>> simulateLoan(
      @RequestBody LoanSimulationVariationDto simulationDto) {
    return new ResponseEntity<>(loanSimulationService.simulateLoan(simulationDto),
        HttpStatus.OK);
  }

  @PostMapping(value = "/portions/conversion/currency/{currency}")
  public ResponseEntity<List<LoanPortionDto>> convertLoanPortionsValues(
      @RequestBody List<LoanPortionDto> portions,
      @RequestParam(name = "loanCurrencyId") Long loanCurrencyId,
      @RequestParam(name = "fundId") Long fundId,
      @PathVariable String currency
  ) {
    return new ResponseEntity<>(loanSimulationService.convertLoanPortionsValues(portions, loanCurrencyId, fundId, currency), HttpStatus.OK);
  }

}
