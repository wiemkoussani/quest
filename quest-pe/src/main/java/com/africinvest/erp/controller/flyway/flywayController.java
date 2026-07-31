package com.africinvest.erp.controller.flyway;


import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.Company.IAlertService;
import com.africinvest.erp.service.roleBasedAccessManagemet.IRoleBasedAccessManagementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/flyway")
public class flywayController {

  private final IRoleBasedAccessManagementService roleBasedAccessManagementService;
  private final IAlertService alertService;


  @Deprecated
  @GetMapping("/migration")
  public ResponseEntity<Object> getFileXlsxAsJson() {
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @GetMapping("/dynamic-role-to-old-investors-and-companies")
  public ResponseEntity<Void> addDynamicRoleToOldInvestorsAndCompanies() {
    roleBasedAccessManagementService.addDynamicRoleToOldInvestorsAndCompanies();
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @GetMapping("/alert-related-to-migration")
  public ResponseEntity<Void> updateAlertRelatedTo() {
    alertService.migrateAlertRelatedTo();
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @GetMapping("/alert-assignees-migration")
  public ResponseEntity<Void> updateAlertAssignees() throws DealNotFoundException {
    alertService.migrateAlertAssignees();
    return new ResponseEntity<>(HttpStatus.OK);
  }
}
