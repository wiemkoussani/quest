package com.africinvest.erp.controller.parameters;

import com.africinvest.erp.dto.financial.FinancialAndImpactParametersDto;
import com.africinvest.erp.service.Parameter.IFinancialAndImpactParameterService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/parameters")
public class FinancialAndImpactParameterController {

  private final IFinancialAndImpactParameterService financialAndImpactParameterService;

  @GetMapping(value = "/financial-and-impact")
  public ResponseEntity<FinancialAndImpactParametersDto> getFinancialAndImpactParametersByDeal(
      @RequestParam Long dealId) {
    return new ResponseEntity<>(
        financialAndImpactParameterService.getFinancialAndImpactParameters(dealId), HttpStatus.OK);
  }

  @GetMapping(value = "/companies/financial-and-impact")
  public ResponseEntity<FinancialAndImpactParametersDto> getFinancialAndImpactParametersByCompany(
      @RequestParam Long companyId) {
    return new ResponseEntity<>(
        financialAndImpactParameterService.getFinancialAndImpactParametersByCompany(companyId), HttpStatus.OK);
  }

}
