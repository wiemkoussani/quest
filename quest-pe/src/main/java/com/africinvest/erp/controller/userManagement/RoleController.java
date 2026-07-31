package com.africinvest.erp.controller.userManagement;

import com.africinvest.erp.dto.userManagement.OperationDto;
import com.africinvest.erp.dto.userManagement.RoleDto;
import com.africinvest.erp.exception.RoleNotFoundException;
import com.africinvest.erp.service.UserManagement.IRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/roles")
public class RoleController {

  private final IRoleService roleService;

  @GetMapping()
  public ResponseEntity<List<RoleDto>> getRoles(
      @RequestParam(name = "roleType", required = true, defaultValue = "STATIC") String roleType) {
    ResponseEntity<List<RoleDto>> responseEntity;
    List<RoleDto> rolesList = roleService.getRoles(roleType);
    responseEntity = new ResponseEntity<>(rolesList, HttpStatus.OK);
    return responseEntity;
  }

  /*
   * New Role View
   */

  @PostMapping()
  @PreAuthorize(value = "hasPermission(#user,'addRole')")
  public ResponseEntity<RoleDto> postNewRole(@RequestBody @Valid RoleDto roleDto) {
    ResponseEntity<RoleDto> responseEntity = new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    if (roleDto != null) {
      RoleDto role = roleService.saveRole(roleDto);
      if (role != null) {
        responseEntity = new ResponseEntity<>(role, HttpStatus.CREATED);
      }
    }
    return responseEntity;
  }

  @PutMapping()
  @PreAuthorize(value = "hasPermission(#user,'editRole')")
  public ResponseEntity<RoleDto> putRole(@RequestBody @Valid RoleDto roleDto) {
    ResponseEntity<RoleDto> responseEntity = new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    if (roleDto != null) {
      RoleDto role = roleService.saveRole(roleDto);
      if (role != null) {
        responseEntity = new ResponseEntity<>(role, HttpStatus.OK);
      }
    }
    return responseEntity;
  }


  @GetMapping(value = "/{roleId}")
  public ResponseEntity<RoleDto> getRole(@PathVariable Long roleId) {
    ResponseEntity<RoleDto> responseEntity = null;
    try {
      responseEntity = new ResponseEntity<>(roleService.getRole(roleId), HttpStatus.OK);
    } catch (RoleNotFoundException e) {
      responseEntity = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    return responseEntity;
  }

  @PutMapping(value = "/disable")
  public ResponseEntity<Void> disableRoles(@Validated @RequestBody List<RoleDto> rolesToDisable) {
    ResponseEntity<Void> responseEntity = null;
    try {
      roleService.disableRole(rolesToDisable);
      responseEntity = new ResponseEntity<>(HttpStatus.OK);
    } catch (RoleNotFoundException e) {
      responseEntity = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    return responseEntity;
  }

  @GetMapping(value = "/current")
  public ResponseEntity<List<OperationDto>> getCurrentUserRoles() {
    ResponseEntity<List<OperationDto>> responseEntity = null;
    List<OperationDto> rolesList = roleService.getCurrentRoles();
    responseEntity = new ResponseEntity<>(rolesList, HttpStatus.OK);
    return responseEntity;
  }


  @GetMapping(value = "/static")
  public ResponseEntity<List<RoleDto>> getStaticRoles() {
    return new ResponseEntity<>(
        roleService.getStaticRolesDto(), HttpStatus.OK);
  }
}
