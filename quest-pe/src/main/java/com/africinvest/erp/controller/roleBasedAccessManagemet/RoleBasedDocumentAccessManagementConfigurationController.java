package com.africinvest.erp.controller.roleBasedAccessManagemet;

import com.africinvest.erp.dto.fund.FundDocumentAccessConfigDto;
import com.africinvest.erp.service.roleBasedAccessManagemet.IRoleBasedDocumentAccessManagementConfigurationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/access-management/document-access-config")
public class RoleBasedDocumentAccessManagementConfigurationController {

  private final IRoleBasedDocumentAccessManagementConfigurationService roleBasedDocumentAccessManagementConfigurationService;

  @PostMapping(value = "/funds/{fundId}")
  public ResponseEntity<Void> saveFundDocumentAccessConfig(@PathVariable Long fundId,
      @RequestBody FundDocumentAccessConfigDto fundDocumentAccessConfigDto) {
    roleBasedDocumentAccessManagementConfigurationService.saveFundDocumentAccessConfig(fundId,
        fundDocumentAccessConfigDto);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @GetMapping(value = "/funds/{fundId}/revision/{revisionId}")
  public ResponseEntity<FundDocumentAccessConfigDto> getFundDocumentAccessConfig(
      @PathVariable Long fundId, @PathVariable Integer revisionId) {
    return new ResponseEntity<>(
        roleBasedDocumentAccessManagementConfigurationService.getFundDocumentAccessConfig(fundId, revisionId),
        HttpStatus.OK);
  }

  @PostMapping(value = "/deals/{dealId}")
  public ResponseEntity<Void> saveDealDocumentAccessConfig(@PathVariable Long dealId,
      @RequestBody FundDocumentAccessConfigDto fundDocumentAccessConfigDto) {
    roleBasedDocumentAccessManagementConfigurationService.saveDealDocumentAccessConfig(dealId,
        fundDocumentAccessConfigDto);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @GetMapping(value = "/deals/{dealId}/revision/{revisionId}")
  public ResponseEntity<FundDocumentAccessConfigDto> getDealDocumentAccessConfig(
      @PathVariable Long dealId, @PathVariable Integer revisionId) {
    return new ResponseEntity<>(
        roleBasedDocumentAccessManagementConfigurationService.getDealDocumentAccessConfig(dealId, revisionId),
        HttpStatus.OK);
  }

}
