package com.africinvest.erp.controller.loans;

import com.africinvest.erp.dto.loan.LoanConfigurationDto;
import com.africinvest.erp.service.loan.ILoansConfigurationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/loans/configurations")
public class LoansConfigurationController {

  private final ILoansConfigurationService loanConfigurationService;


  @PostMapping()
  public ResponseEntity<Void> saveConfiguration(@RequestBody LoanConfigurationDto configDto) {
    loanConfigurationService.saveLoanConfiguration(configDto);
    return new ResponseEntity<>(HttpStatus.CREATED);
  }

  @GetMapping()
  public ResponseEntity<List<LoanConfigurationDto>> getLoanConfiguration() {
    return new ResponseEntity<>(loanConfigurationService.getLoanConfiguration(),
        HttpStatus.OK);
  }

}
