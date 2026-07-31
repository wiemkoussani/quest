package com.africinvest.erp.controller.roleBasedAccessManagemet;

import com.africinvest.erp.dto.configuration.DynamicRoleBasedAccessConfigurationDto;
import com.africinvest.erp.service.roleBasedAccessManagemet.IRoleBasedAccessManagementConfigurationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/access-management/configurations")
public class RoleBasedAccessManagementConfigurationController {

  private final IRoleBasedAccessManagementConfigurationService roleBasedAccessManagementConfigurationService;


  @PostMapping(value = "/{entityId}")
  public ResponseEntity<Void> saveFundRoleBasedConfiguration(@PathVariable Long entityId,
      @RequestBody DynamicRoleBasedAccessConfigurationDto configurationDto) {
    roleBasedAccessManagementConfigurationService.saveEntityRoleBasedConfiguration(entityId, configurationDto);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @GetMapping(value = "/{entityId}")
  public ResponseEntity<DynamicRoleBasedAccessConfigurationDto> getFundRoleBasedAccessConfiguration(
      @PathVariable Long entityId) {
    return new ResponseEntity<>(
        roleBasedAccessManagementConfigurationService.getEntityRoleBasedAccessConfiguration(entityId),
        HttpStatus.OK);
  }

  @PostMapping(value = "/deals/{dealId}")
  public ResponseEntity<Void> saveDealRoleBasedConfiguration(@PathVariable Long dealId,
      @RequestBody DynamicRoleBasedAccessConfigurationDto configurationDto) {
    roleBasedAccessManagementConfigurationService.saveDealRoleBasedConfiguration(dealId, configurationDto);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @GetMapping(value = "/deals/{dealId}")
  public ResponseEntity<DynamicRoleBasedAccessConfigurationDto> getDealRoleBasedAccessConfiguration(
      @PathVariable Long dealId) {
    return new ResponseEntity<>(
        roleBasedAccessManagementConfigurationService.getDealRoleBasedAccessConfiguration(dealId),
        HttpStatus.OK);
  }
}
