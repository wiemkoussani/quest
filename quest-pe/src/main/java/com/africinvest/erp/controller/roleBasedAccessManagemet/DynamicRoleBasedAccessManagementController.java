package com.africinvest.erp.controller.roleBasedAccessManagemet;

import com.africinvest.erp.dto.userManagement.RoleDto;
import com.africinvest.erp.service.roleBasedAccessManagemet.IRoleBasedAccessManagementService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/access-management/dynamic-roles")
public class DynamicRoleBasedAccessManagementController {

  private final IRoleBasedAccessManagementService roleBasedAccessManagementService;

  @GetMapping(value = "/all")
  public ResponseEntity<List<RoleDto>> getAllDynamicRoles() {
    return new ResponseEntity<>(
        roleBasedAccessManagementService.getAllDynamicRoles(), HttpStatus.OK);
  }

  @GetMapping(value = "/related/{id}")
  public ResponseEntity<RoleDto> getRelatedDynamicRole(@PathVariable Long id) {
    return new ResponseEntity<>(
        roleBasedAccessManagementService.getRelatedDynamicRole(id), HttpStatus.OK);
  }

}
