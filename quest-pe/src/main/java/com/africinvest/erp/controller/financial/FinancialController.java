package com.africinvest.erp.controller.financial;

import com.africinvest.erp.dto.financial.FinancialDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.Financial.IFinancialService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/financials")
public class FinancialController {


  private final IFinancialService financialService;


  @GetMapping(value = "/{financialId}")
  public ResponseEntity<FinancialDto> getFinancial(@PathVariable Long financialId) {
    return new ResponseEntity<>(
        financialService.getFinancialById(financialId),
        HttpStatus.OK);
  }


  @GetMapping(value = "/deals/{dealId}")
  public ResponseEntity<List<FinancialDto>> getDealCompanyFinancials(@PathVariable Long dealId) {

    try {
      return new ResponseEntity<>(
          financialService.getDealCompanyFinancials(dealId),
          HttpStatus.OK);
    } catch (DealNotFoundException | CompanyNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

  }

  @GetMapping(value = "/companies/{companyId}")
  public ResponseEntity<List<FinancialDto>> getCompanyFinancials(@PathVariable Long companyId) {

    try {
      return new ResponseEntity<>(
          financialService.getCompanyFinancials(companyId),
          HttpStatus.OK);
    } catch (CompanyNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

  }

  @DeleteMapping(value = "/{financialId}")
  public void deleteFinancial(@PathVariable Long financialId) {
    financialService.deleteFinancial(financialId);
  }


  @GetMapping(value = "/inv-portal/{financialId}")
  public ResponseEntity<FinancialDto> getPortalFinancial(@PathVariable Long financialId) {
    return new ResponseEntity<>(
        financialService.getFinancialById(financialId),
        HttpStatus.OK);
  }


}
