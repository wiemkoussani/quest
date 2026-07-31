package com.africinvest.erp.controller.roleBasedAccessManagemet;

import com.africinvest.erp.dto.configuration.DynamicRoleBasedAccessConfigurationDto;
import com.africinvest.erp.dto.fund.FundDocumentAccessConfigDto;
import com.africinvest.erp.exception.TaskValidatedException;
import com.africinvest.erp.exception.UnrequiredDeleteValidationException;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.service.roleBasedAccessManagemet.IRoleBasedAccessManagementTasksService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/access-management/tasks")
public class RoleBasedAccessManagementTasksController {

  private final IRoleBasedAccessManagementTasksService roleBasedAccessManagementTasksService;


  @PostMapping(value = "/{entityId}/generate")
  public ResponseEntity<?> createConfigTask(@PathVariable Long entityId,
      @RequestBody DynamicRoleBasedAccessConfigurationDto configurationDto) {
    try {
      roleBasedAccessManagementTasksService.createConfigurationTask(entityId, configurationDto);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (UnrequiredDeleteValidationException e) {
      return new ResponseEntity<>(HttpStatus.CONFLICT);
    } catch (UserNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (TaskValidatedException e) {
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }
  }

  @PostMapping(value = "/deals/{dealId}/generate")
  public ResponseEntity<?> createDealConfigTask(@PathVariable Long dealId,
      @RequestBody DynamicRoleBasedAccessConfigurationDto configurationDto) {
    try {
      roleBasedAccessManagementTasksService.createDealConfigurationTask(dealId, configurationDto);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (UnrequiredDeleteValidationException e) {
      return new ResponseEntity<>(HttpStatus.CONFLICT);
    } catch (UserNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (TaskValidatedException e) {
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }
  }

  @PostMapping(value = "/deals/{dealId}/generate/documents")
  public ResponseEntity<?> createDealDocumentConfigTask(@PathVariable Long dealId,
      @RequestBody FundDocumentAccessConfigDto configurationDto) {
    try {
      roleBasedAccessManagementTasksService.createDealDocumentConfigurationTask(dealId,
          configurationDto);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (UnrequiredDeleteValidationException e) {
      return new ResponseEntity<>(HttpStatus.CONFLICT);
    } catch (UserNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (TaskValidatedException e) {
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }
  }
}
