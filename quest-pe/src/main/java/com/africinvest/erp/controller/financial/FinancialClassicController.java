package com.africinvest.erp.controller.financial;

import com.africinvest.erp.dto.financial.FinancialClassicDto;
import com.africinvest.erp.dto.financial.FinancialDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.Financial.IFinancialClassicService;
import com.africinvest.erp.service.Financial.IFinancialService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/financials/classic")
public class FinancialClassicController {

  private final IFinancialClassicService financialClassicService;
  private final IFinancialService financialService;


  @GetMapping(value = "/{financialClassicId}")
  public ResponseEntity<FinancialClassicDto> getFinancialClassic(
      @PathVariable Long financialClassicId) {
    return new ResponseEntity<>(
        financialClassicService.getFinancialClassicById(financialClassicId), HttpStatus.OK);
  }

  @GetMapping(value = "/comparator/{companyId}/{year}/{report}")
  public ResponseEntity<FinancialClassicDto> getComparatorFinancialClassic(
      @PathVariable Long companyId,
      @PathVariable Integer year, @PathVariable String report) {
    return new ResponseEntity<>(
        financialClassicService.getComparatorFinancialClassic(companyId, year, report),
        HttpStatus.OK);
  }

  @GetMapping(value = "/inv-portal/comparator/{companyId}/{year}/{report}")
  public ResponseEntity<FinancialClassicDto> getPortalComparatorFinancialClassic(
      @PathVariable Long companyId,
      @PathVariable Integer year, @PathVariable String report) {

    return new ResponseEntity<>(
        financialClassicService.getComparatorFinancialClassic(companyId, year, report),
        HttpStatus.OK);
  }

  @PostMapping(value = "/deals/{dealId}")
  public ResponseEntity<FinancialDto> saveCompanyFinancialClassics(@PathVariable Long dealId,
      @RequestBody FinancialClassicDto financial) {
    try {
      return new ResponseEntity<>(financialService.saveFinancials(dealId, financial),
          HttpStatus.CREATED);
    } catch (DealNotFoundException | CompanyNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping(value = "/companies/{companyId}")
  public ResponseEntity<FinancialDto> saveFinancialClassics(@PathVariable Long companyId,
      @RequestBody FinancialClassicDto financial) {
    try {
      return new ResponseEntity<>(
          financialService.saveFinancialsByCompany(companyId, financial),
          HttpStatus.CREATED);
    } catch (CompanyNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

}
