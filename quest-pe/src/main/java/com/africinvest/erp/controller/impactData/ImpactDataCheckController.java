package com.africinvest.erp.controller.impactData;

import com.africinvest.erp.service.impactData.IImpactDataCheckService;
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
@RequestMapping("/erp/impacts/check")
public class ImpactDataCheckController {

  private final IImpactDataCheckService impactDataCheckService;


  @GetMapping(value = "/exists")
  public ResponseEntity<Map<String, Boolean>> checkIfFinancialExist(@RequestParam Long dealId,
      @RequestParam Integer year) {
    Map<String, Boolean> result = new HashMap<>();
    result.put("result", impactDataCheckService.checkImpactDataExistence(dealId, year));
    return new ResponseEntity<>(result, HttpStatus.OK);
  }

  @GetMapping(value = "/exists/companies")
  public ResponseEntity<Map<String, Boolean>> checkIfCompanyImpactExist(
      @RequestParam Long companyId,
      @RequestParam Integer year) {
    Map<String, Boolean> result = new HashMap<>();
    result.put("result", impactDataCheckService.checkCompanyImpactDataExistence(companyId, year));
    return new ResponseEntity<>(result, HttpStatus.OK);
  }
}
