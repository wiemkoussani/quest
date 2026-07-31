package com.africinvest.erp.controller.financial;

import com.africinvest.erp.dto.financial.FinancialDto;
import com.africinvest.erp.dto.financial.FinancialInsuranceDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.Financial.IFinancialInsuranceService;
import com.africinvest.erp.service.Financial.IFinancialService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/financials/insurances")
public class FinancialInsuranceController {

  private final IFinancialInsuranceService financialInsuranceService;
  private final IFinancialService financialService;


  @GetMapping(value = "/{financialInsuranceId}")
  public ResponseEntity<FinancialInsuranceDto> getFinancialInsurance(
      @PathVariable Long financialInsuranceId) {
    return new ResponseEntity<>(
        financialInsuranceService.getFinancialInsuranceById(financialInsuranceId), HttpStatus.OK);
  }

  @GetMapping(value = "/comparator/{companyId}/{year}/{report}")
  public ResponseEntity<FinancialInsuranceDto> getComparatorFinancialInsurance(
      @PathVariable Long companyId,
      @PathVariable Integer year, @PathVariable String report) {
    return new ResponseEntity<>(
        financialInsuranceService.getComparatorFinancialInsurance(companyId, year, report),
        HttpStatus.OK);
  }

  @GetMapping(value = "/inv-portal/comparator/{companyId}/{year}/{report}")
  public ResponseEntity<FinancialInsuranceDto> getPortalComparatorFinancialInsurance(
      @PathVariable Long companyId,
      @PathVariable Integer year, @PathVariable String report) {
    return new ResponseEntity<>(
        financialInsuranceService.getComparatorFinancialInsurance(companyId, year, report),
        HttpStatus.OK);
  }

  @PostMapping(value = "/deals/{dealId}")
  public ResponseEntity<FinancialDto> saveCompanyFinancialInsurances(@PathVariable Long dealId,
      @RequestBody FinancialInsuranceDto financial) {
    try {
      return new ResponseEntity<>(financialService.saveFinancials(dealId, financial),
          HttpStatus.CREATED);
    } catch (DealNotFoundException | CompanyNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping(value = "/companies/{companyId}")
  public ResponseEntity<FinancialDto> saveFinancialInsurances(@PathVariable Long companyId,
      @RequestBody FinancialInsuranceDto financial) {
    try {
      return new ResponseEntity<>(
          financialService.saveFinancialsByCompany(companyId, financial),
          HttpStatus.CREATED);
    } catch (CompanyNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

}
