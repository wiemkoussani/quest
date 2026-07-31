package com.africinvest.erp.controller.investor;

import com.africinvest.erp.service.Investor.IInvestorVehicleService;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/investors")
public class InvestorVehicleCheckController {

  private final IInvestorVehicleService investorVehicleService;

  @PostMapping(value = "/{parentInvestorId}/vehicles/check/name-existence")
  public ResponseEntity<Map<String, Boolean>> checkCompanyNameExistence(@PathVariable Long parentInvestorId,
      @RequestBody(required = true) String vehicleName) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("result", investorVehicleService.checkNameAndParentInvestorExistence(vehicleName, parentInvestorId));
    return new ResponseEntity<>(map, HttpStatus.OK);
  }
}
