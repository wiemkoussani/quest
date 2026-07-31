package com.africinvest.erp.controller.accessRights;

import com.africinvest.erp.dto.accessRights.PrivilegeDto;
import com.africinvest.erp.service.accessRights.IAccessRightsDefaultService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/erp/access-right")
@AllArgsConstructor
public class PrivilegeController {

  private final IAccessRightsDefaultService accessRightsDefaultService;

  @GetMapping("/set/{moduleName}/{id}")
  public ResponseEntity<PrivilegeDto> getPrivilegeSet(@PathVariable String moduleName, @PathVariable Long id) {
    PrivilegeDto privilegeSet = accessRightsDefaultService.getPrivilegeSet(moduleName.toUpperCase(), id);
    return ResponseEntity.ok(privilegeSet);
  }

  @GetMapping("/fund/{fundId}/subModule/{subModuleName}/level/{level}")
  public ResponseEntity<Boolean> canAccessFundSubModule(@PathVariable Long fundId, @PathVariable String subModuleName,
      @PathVariable Long level) {
    Boolean hasAccess = accessRightsDefaultService.canAccessFundSection(fundId, subModuleName, level);
    return ResponseEntity.ok(hasAccess);
  }

  @GetMapping("/loan/{loanId}/level/{level}")
  public ResponseEntity<Boolean> canAccessLoan(@PathVariable Long loanId, @PathVariable Long level) {
    Boolean hasAccess = accessRightsDefaultService.canAccessLoan(loanId, level);
    return ResponseEntity.ok(hasAccess);
  }

  @GetMapping("/fundCashFlow/{fundCashFlowId}/level/{level}")
  public ResponseEntity<Boolean> canAccessFundCashFlow(@PathVariable Long fundCashFlowId, @PathVariable Long level) {
    Boolean hasAccess = accessRightsDefaultService.canAccessFundCashFlow(fundCashFlowId, level);
    return ResponseEntity.ok(hasAccess);
  }

  @GetMapping("/fundRaising/{fundRaisingId}/level/{level}")
  public ResponseEntity<Boolean> canAccessFundRaising(@PathVariable Long fundRaisingId, @PathVariable Long level) {
    Boolean hasAccess = accessRightsDefaultService.canAccessFundRaising(fundRaisingId, level);
    return ResponseEntity.ok(hasAccess);
  }

  @GetMapping("/deal-history/{dealId}")
  public ResponseEntity<Long> getDealHistoryPrivilegeLevel(@PathVariable Long dealId) {
    Long privilegeLevel = accessRightsDefaultService.getDealHistoryPrivilegeLevel(dealId);
    return ResponseEntity.ok(privilegeLevel);
  }
}
