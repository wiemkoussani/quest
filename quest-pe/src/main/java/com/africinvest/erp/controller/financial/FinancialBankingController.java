package com.africinvest.erp.controller.financial;

import com.africinvest.erp.dto.financial.FinancialBankingDto;
import com.africinvest.erp.dto.financial.FinancialDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.Financial.IFinancialBankingService;
import com.africinvest.erp.service.Financial.IFinancialService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/financials/banking")
public class FinancialBankingController {

  private final IFinancialBankingService financialBankingService;
  private final IFinancialService financialService;


  @GetMapping(value = "/{financialBankingId}")
  public ResponseEntity<FinancialBankingDto> getFinancialBanking(
      @PathVariable Long financialBankingId) {
    ResponseEntity<FinancialBankingDto> responseEntity;
    responseEntity = new ResponseEntity<>(
        financialBankingService.getFinancialBankingById(financialBankingId), HttpStatus.OK);
    return responseEntity;
  }

  @GetMapping(value = "/comparator/{companyId}/{year}/{report}")
  public ResponseEntity<FinancialBankingDto> getComparatorFinancialBanking(
      @PathVariable Long companyId,
      @PathVariable Integer year, @PathVariable String report) {
    return new ResponseEntity<>(
        financialBankingService.getComparatorFinancialBanking(companyId, year, report),
        HttpStatus.OK);
  }

  @GetMapping(value = "/inv-portal/comparator/{companyId}/{year}/{report}")
  public ResponseEntity<FinancialBankingDto> getPortalComparatorFinancialBanking(
      @PathVariable Long companyId,
      @PathVariable Integer year, @PathVariable String report) {
    return new ResponseEntity<>(
        financialBankingService.getComparatorFinancialBanking(companyId, year, report),
        HttpStatus.OK);
  }

  @PostMapping(value = "/deals/{dealId}")
  public ResponseEntity<FinancialDto> saveCompanyFinancialBanking(@PathVariable Long dealId,
      @RequestBody FinancialBankingDto financial) {
    try {
      return new ResponseEntity<>(financialService.saveFinancials(dealId, financial),
          HttpStatus.CREATED);
    } catch (DealNotFoundException | CompanyNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping(value = "/companies/{companyId}")
  public ResponseEntity<FinancialDto> saveFinancialBanking(@PathVariable Long companyId,
      @RequestBody FinancialBankingDto financial) {
    try {
      return new ResponseEntity<>(
          financialService.saveFinancialsByCompany(companyId, financial),
          HttpStatus.CREATED);
    } catch (CompanyNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }
}
