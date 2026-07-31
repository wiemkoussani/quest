package com.africinvest.erp.controller.accessRights;

import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import java.util.Map;
import java.util.Set;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/erp/access-rights")
@AllArgsConstructor
public class AccessRightsSpecificationController {

  private final IAccessRightsSpecificationService accessRightsSpecificationService;

  @GetMapping("/user/{userId}/entityIds")
  public ResponseEntity<Map<AccessRightsModuleEnum, Set<Long>>> getEntityIdsByTypeForUser(
      @PathVariable Long userId,
      @RequestParam(name = "level", defaultValue = "2") Long level) {
    return ResponseEntity.ok(accessRightsSpecificationService.getEntityIdsByTypeForUser(userId, level));
  }

  @GetMapping("/users/entityIds")
  public ResponseEntity<Map<Long, Map<AccessRightsModuleEnum, Set<Long>>>> getEntityIdsByTypeForAllUsers(
      @RequestParam(name = "level", defaultValue = "2") Long level) {
    return ResponseEntity.ok(accessRightsSpecificationService.getEntityIdsByTypeForAllUsers(level));
  }
}