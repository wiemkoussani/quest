package com.africinvest.erp.controller.roleBasedAccessManagemet;

import com.africinvest.erp.dto.configuration.AccessConfigurationUserVariationDto;
import com.africinvest.erp.dto.configuration.AuthorizedUsersByOperationDto;
import com.africinvest.erp.service.roleBasedAccessManagemet.IRoleBasedAccessManagementService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/access-management")
public class RoleBasedAccessManagementController {

  private final IRoleBasedAccessManagementService roleBasedAccessManagementService;


  @PostMapping(value = "/authorized-users/operations")
  public ResponseEntity<AuthorizedUsersByOperationDto> extractAuthorizedUsersByOperation(
      @RequestBody AuthorizedUsersByOperationDto dto,
      @RequestParam(name = "dynamicConfigId", required = false) Long dynamicConfigId) {
    return new ResponseEntity<>(
        roleBasedAccessManagementService.extractAuthorizedUsersByOperation(dto, dynamicConfigId),
        HttpStatus.OK);
  }


  @PostMapping(value = "/user-variation-between-configuration")
  public ResponseEntity<AccessConfigurationUserVariationDto> extractUserVariationBetweenConfiguration(
      @RequestBody List<AuthorizedUsersByOperationDto> configurations) {
    return new ResponseEntity<>(
        roleBasedAccessManagementService.extractUserVariationBetweenConfiguration(configurations),
        HttpStatus.OK);
  }


  @Deprecated
  @GetMapping(value = "/rbacRoleMigration")
  public void migrateRbacConfigurations() {
    roleBasedAccessManagementService.migrateConfigurations();
  }

  @Deprecated
  @GetMapping(value = "/documentRbacMigration")
  public void migrateDocumentConfigurations() {
    roleBasedAccessManagementService.migrateDocumentConfigurations();
  }

}
