package com.africinvest.erp.controller.Audit;

import com.africinvest.erp.dto.configuration.DynamicRoleBasedAccessConfigurationDto;
import com.africinvest.erp.service.Audit.IEntityAuditDynamicRoleBasedAccessConfigurationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/entities/revisions/dynamic-role-based-access-configuration")
public class EntityAuditDynamicRoleBasedAccessConfigurationController {
  private final IEntityAuditDynamicRoleBasedAccessConfigurationService entityAuditDynamicRoleBasedAccessConfigurationService;


  @GetMapping(value = "/investors/{investorId}/{revisionNumber}")
  public ResponseEntity<DynamicRoleBasedAccessConfigurationDto> findEntityRoleBasedAccessConfigurationRevision(
      @PathVariable Long investorId, @PathVariable Integer revisionNumber) {
    ResponseEntity<DynamicRoleBasedAccessConfigurationDto> response;

    try {
      response = new ResponseEntity<>(
          entityAuditDynamicRoleBasedAccessConfigurationService.findEntityRoleBasedAccessConfigurationRevision(investorId,
              revisionNumber), HttpStatus.OK);
    } catch (Exception e) {
      response = new ResponseEntity<>(HttpStatus.NOT_FOUND);

    }
    return response;

  }

  @GetMapping(value = "/deals/{dealId}/{revisionNumber}")
  public ResponseEntity<DynamicRoleBasedAccessConfigurationDto> getDealRoleBasedAccessConfigurationRevision(
      @PathVariable Long dealId, @PathVariable Integer revisionNumber) {
    ResponseEntity<DynamicRoleBasedAccessConfigurationDto> response;

    try {
      response = new ResponseEntity<>(
          entityAuditDynamicRoleBasedAccessConfigurationService.getDealRoleBasedAccessConfigurationRevision(dealId, revisionNumber),
          HttpStatus.OK);
    } catch (Exception e) {
      response = new ResponseEntity<>(HttpStatus.NOT_FOUND);

    }
    return response;

  }

}
