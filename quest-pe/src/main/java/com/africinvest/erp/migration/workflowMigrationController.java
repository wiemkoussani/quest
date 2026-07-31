package com.africinvest.erp.migration;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/erp/workflowMigration")
@RequiredArgsConstructor
public class workflowMigrationController {

  private final IMigrationService migrationService;

  @GetMapping
  public ResponseEntity<Void> workflowMigration() {
    ResponseEntity<Void> result;
    try {
      migrationService.migrateToRecentWorkflowStructure();
      result = new ResponseEntity<Void>(HttpStatus.OK);
    } catch (Exception e) {
      result = new ResponseEntity<Void>(HttpStatus.NOT_ACCEPTABLE);
    }
    return result;
  }
}
