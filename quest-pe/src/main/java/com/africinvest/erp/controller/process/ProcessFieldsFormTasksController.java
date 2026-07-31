package com.africinvest.erp.controller.process;

import com.africinvest.erp.dto.task.FillFieldsFormProcessTaskBodyDto;
import com.africinvest.erp.dto.task.MissingMandatoryFieldsDto;
import com.africinvest.erp.dto.task.TaskFormFieldsDto;
import com.africinvest.erp.dto.task.ValidationFieldsFormProcessTaskBodyDto;
import com.africinvest.erp.dto.workflow.ValidationFormTaskResponseDto;
import com.africinvest.erp.exception.AfricinvestEntitySummaryNotFoundException;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.service.process.IProcessFieldsFormTasksService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/process/fields-form-tasks")
public class ProcessFieldsFormTasksController {

  private final IProcessFieldsFormTasksService processFieldsFormTasksService;


  @PostMapping(value = "/fill/{id}")
  public void respondFieldsFormTask(@RequestBody TaskFormFieldsDto taskBody, @PathVariable() Long id)
      throws DealNotFoundException, AfricinvestEntitySummaryNotFoundException {
    processFieldsFormTasksService.respondFieldsFormTask(id, taskBody);
  }

  @GetMapping(value = "/fill/{id}")
  public ResponseEntity<FillFieldsFormProcessTaskBodyDto> getFillFieldsFormProcessTaskBodyById(
      @PathVariable Long id, Principal principal)
      throws UserNotFoundException, CompanyNotFoundException, DealNotFoundException {
    return new ResponseEntity<>(
        processFieldsFormTasksService.getFillFieldsFormProcessTaskBodyById(id, principal),
        HttpStatus.OK);
  }

  @PostMapping(value = "/validate/{id}")
  public MissingMandatoryFieldsDto validFieldsFormTask(@RequestBody TaskFormFieldsDto taskBody,
                                                       @PathVariable() Long id) {
    return processFieldsFormTasksService.allFieldsAreFilled(id, taskBody);
  }


  @GetMapping(value = "/validate/{id}")
  public ResponseEntity<ValidationFieldsFormProcessTaskBodyDto> getValidateFieldsFormProcessTaskBodyById(
      @PathVariable Long id, Principal principal)
      throws UserNotFoundException, CompanyNotFoundException, DealNotFoundException {
    return new ResponseEntity<>(
        processFieldsFormTasksService.getValidateFieldsFormProcessTaskBodyById(id, principal),
        HttpStatus.OK);
  }

  @PutMapping(value = "/respond")
  public ResponseEntity<Void> respondToProcessValidationFormTask(
      @RequestBody ValidationFormTaskResponseDto taskResponse)
      throws DealNotFoundException, AfricinvestEntitySummaryNotFoundException {
    processFieldsFormTasksService.respondToProcessValidationFormTask(taskResponse);
    return new ResponseEntity<>(HttpStatus.OK);
  }
}
