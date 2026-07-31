package com.africinvest.erp.controller.userManagement;

import com.africinvest.erp.dto.userManagement.AIUserRoleViewDto;
import com.africinvest.erp.service.UserManagement.IRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/users/roles")
public class UserRoleController {

  private final IRoleService roleService;


  @GetMapping()
  public ResponseEntity<List<AIUserRoleViewDto>> getUserRole() {
    List<AIUserRoleViewDto> usersRoleList = roleService.getUserRole();
    return new ResponseEntity<>(usersRoleList, HttpStatus.OK);
  }

  @PutMapping()
  public ResponseEntity<Void> updateUserRoles(
      @RequestBody @Valid List<AIUserRoleViewDto> userRoleList) {
    ResponseEntity<Void> responseEntity = new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    if (userRoleList != null) {
      boolean isUpdated = roleService.updateUserRoles(userRoleList);
      if (isUpdated) {
        responseEntity = new ResponseEntity<>(HttpStatus.NO_CONTENT);
      }
    }
    return responseEntity;
  }


  @PostMapping(value = "/validate/role-name")
  Map<String, Boolean> validateRoleName(@RequestBody String roleName) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("alreadyExists", roleService.validateRoleName(roleName));
    return map;
  }
}
