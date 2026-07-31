package com.africinvest.erp.controller.investor;

import com.africinvest.erp.dto.deliverables.ScenariosVisibilityParams;
import com.africinvest.erp.service.Investor.IInvestorScenariosVisibilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/investors/scenarios-visibility")
public class InvestorScenariosVisibilityController {

  private final IInvestorScenariosVisibilityService investorScenariosVisibilityService;

  @PostMapping()
  public ResponseEntity<ScenariosVisibilityParams> saveScenariosVisibility(
      @RequestBody ScenariosVisibilityParams selectedScenarios) {
    return new ResponseEntity<>(
        investorScenariosVisibilityService.saveScenariosVisibility(selectedScenarios), HttpStatus.CREATED);
  }

  @GetMapping()
  public ResponseEntity<ScenariosVisibilityParams> getScenariosVisibility() {
    return new ResponseEntity<>(investorScenariosVisibilityService.getScenariosVisibility(),
        HttpStatus.OK);
  }
}
