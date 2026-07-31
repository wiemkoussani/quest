package com.africinvest.erp.controller.financial;

import com.africinvest.erp.service.Financial.IFinancialsCheckService;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/financials/check")
public class FinancialsCheckController {

  private final IFinancialsCheckService financialCheckService;


  @GetMapping(value = "/exists")
  public ResponseEntity<Map<String, Boolean>> checkIfFinancialExist(@RequestParam Long dealId,
      @RequestParam Long financialTypeId, @RequestParam Integer year) {
    Map<String, Boolean> result = new HashMap<>();
    result.put("result", financialCheckService.checkFinancialExistence(dealId, financialTypeId, year));
    return new ResponseEntity<>(result, HttpStatus.OK);
  }

  @GetMapping(value = "/company/exists")
  public ResponseEntity<Map<String, Boolean>> checkIfFinancialExistByCompany(
      @RequestParam Long companyId,
      @RequestParam Long financialTypeId, @RequestParam Integer year) {
    Map<String, Boolean> result = new HashMap<>();
    result.put("result",
        financialCheckService.checkFinancialExistenceByCompany(companyId, financialTypeId, year));
    return new ResponseEntity<>(result, HttpStatus.OK);
  }

}
