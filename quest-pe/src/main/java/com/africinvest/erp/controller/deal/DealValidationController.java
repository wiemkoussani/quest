package com.africinvest.erp.controller.deal;

import com.africinvest.erp.dto.deal.DealNameCheckDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.Deal.IDealValidationService;
import com.africinvest.erp.service.dealAndCompany.ICompanyDealService;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/deals/check")
public class DealValidationController {

  private final IDealValidationService dealValidationService;
  private final ICompanyDealService companyDealService;


  @PostMapping(value = "/name-existence")
  public ResponseEntity<Map<String, Boolean>> dealNameValidation(
      @RequestBody(required = true) DealNameCheckDto dealNameCheckDto) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("result", dealValidationService.checkDealNameExistence(dealNameCheckDto));
    return new ResponseEntity<>(map, HttpStatus.OK);
  }

  @PostMapping(value = "/follow-on-investment")
  public ResponseEntity<Map<String, Object>> followOnInvestmentValidation(
      @RequestBody(required = true) DealNameCheckDto dealNameCheckDto) {
    Map<String, Object> map = new HashMap<>();
    Boolean followOn = dealValidationService.checkFollowOnInvestment(dealNameCheckDto);
    map.put("result", followOn);
    if (followOn) {
      map.put("followOnWorkflow", dealValidationService.checkFollowOnInvestmentWorkflow(dealNameCheckDto));
    }
    return new ResponseEntity<>(map, HttpStatus.OK);
  }


  @PostMapping(value = "/update-operation-access")
  Map<String, Boolean> checkUpdateOperationAccess(@RequestBody Long dealId) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("hasUpdateOperationAccess",
        dealValidationService.checkUpdateOperationAccessForCurrentUser(dealId));
    return map;
  }

  @PostMapping(value = "/owner")
  Map<String, Boolean> dealOwnerCheck(@RequestBody Long dealId) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("isOwner", dealValidationService.isDealOwnerUpdatable(dealId));
    return map;
  }

  @GetMapping(value = "/deal-existence/{dealId}/company-existence")
  public ResponseEntity<Map<String, Boolean>> verifyDealAndCompanyExistence(
      @PathVariable Long dealId, @RequestParam(name = "companyId", required = false) Long companyId)
      throws DealNotFoundException, CompanyNotFoundException {
    companyId = companyDealService.getDealCompany(dealId).getId();
    return new ResponseEntity<>(
        dealValidationService.verifyDealAndCompanyExistence(dealId, companyId), HttpStatus.OK);
  }
}
