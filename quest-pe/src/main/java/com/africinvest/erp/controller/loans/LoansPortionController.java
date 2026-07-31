package com.africinvest.erp.controller.loans;

import com.africinvest.erp.dto.loan.LoanPortionDto;
import com.africinvest.erp.dto.loan.LoanSimulationVariationDto;
import com.africinvest.erp.service.loan.ILoansPortionService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/loans/portions")
public class LoansPortionController {

  private final ILoansPortionService loanPortionService;


  @PostMapping(value = "/")
  public ResponseEntity<List<LoanPortionDto>> deleteLoanPortion(
      @RequestBody LoanSimulationVariationDto simulationDto) {
    return new ResponseEntity<>(loanPortionService.deleteLoanPortion(simulationDto),
        HttpStatus.OK);
  }

  @PostMapping()
  public ResponseEntity<List<LoanPortionDto>> addLoanPortion(
      @RequestBody LoanSimulationVariationDto simulationDto) {
    return new ResponseEntity<>(loanPortionService.addLoanPortion(simulationDto),
        HttpStatus.OK);
  }

}
