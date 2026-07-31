package com.africinvest.erp.controller.process;

import com.africinvest.erp.dto.workflow.*;
import com.africinvest.erp.exception.RoleNotFoundException;
import com.africinvest.erp.service.process.IProcessInstanceService;
import com.africinvest.erp.service.process.IProcessObsoleteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/process/instances")
public class ProcessInstanceController {

  private final IProcessInstanceService processInstanceService;
  private final IProcessObsoleteService processObsoleteService;

  @PostMapping()
  public ResponseEntity<?> saveProcessInstance(
      @RequestBody ProcessInstanceContextDto processInstanceContextDto)
      throws RoleNotFoundException {
    try {
      ProcessInstanceDto processInstanceDto = processInstanceService
          .saveProcessInstance(processInstanceContextDto);
      return new ResponseEntity<>(processInstanceDto, HttpStatus.CREATED);
    } catch (RoleNotFoundException r) {
      return new ResponseEntity<>(r.getMessage(), HttpStatus.BAD_REQUEST);
    }
  }


  @GetMapping(value = "/{id}")
  public ResponseEntity<ProcessLaunchedInstanceDto> getProcessLaunchedInstance(@PathVariable Long id) {
    return new ResponseEntity<>(
        processInstanceService.getProcessLaunchedInstance(id),
        HttpStatus.OK);
  }


  @GetMapping(value = "/validation-task/{id}")
  public ResponseEntity<ProcessLaunchedInstanceDto> getProcessLaunchedInstanceByValidationTask(
      @PathVariable Long id) {
    return new ResponseEntity<>(
        processInstanceService.getProcessLaunchedInstanceByValidationTask(id), HttpStatus.OK);
  }

  @GetMapping(value = "/validation-step-task/{id}")
  public ResponseEntity<ProcessLaunchedInstanceDto> getProcessLaunchedInstanceByValidationStepTask(
      @PathVariable Long id) {
    return new ResponseEntity<>(
        processInstanceService.getProcessLaunchedInstanceByValidationStepTask(id), HttpStatus.OK);
  }

  @GetMapping(value = "/mandatory-fields-form-task/{id}")
  public ResponseEntity<ProcessLaunchedInstanceDto> getProcessLaunchedInstanceByMandatoryFieldsFormTask(
      @PathVariable Long id) {
    return new ResponseEntity<>(
        processInstanceService.getProcessLaunchedInstanceByMandatoryFieldsFormTask(id),
        HttpStatus.OK);
  }

  @GetMapping(value = "/checklist-task/{id}")
  public ResponseEntity<ProcessLaunchedInstanceDto> getProcessLaunchedInstanceByChecklistTask(
      @PathVariable Long id) {
    return new ResponseEntity<>(
        processInstanceService.getProcessLaunchedInstanceByChecklistTask(id), HttpStatus.OK);
  }

  @GetMapping(value = "/validation-fields-form-task/{id}")
  public ResponseEntity<ProcessLaunchedInstanceDto> getProcessLaunchedInstanceByValidationFieldsFormTask(
      @PathVariable Long id) {
    return new ResponseEntity<>(
        processInstanceService.getProcessLaunchedInstanceByValidationFieldsFormTask(id),
        HttpStatus.OK);
  }

  @GetMapping(value = "/validation-checklist-task/{id}")
  public ResponseEntity<ProcessLaunchedInstanceDto> getProcessLaunchedInstanceByValidationChecklistTask(
      @PathVariable Long id) {
    return new ResponseEntity<>(
        processInstanceService.getProcessLaunchedInstanceByValidationChecklistTask(id),
        HttpStatus.OK);
  }


  @PutMapping(value = "/pause/{processInstanceId}")
  public ResponseEntity<Void> pauseProcessInstance(@PathVariable Long processInstanceId) {
    processInstanceService.pauseProcessInstance(processInstanceId, false);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @PutMapping(value = "/resume/{processInstanceId}")
  public ResponseEntity<Void> resumeProcessInstance(@PathVariable Long processInstanceId) {
    processInstanceService.resumeProcessInstance(processInstanceId);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @PutMapping(value = "/kill/{processInstanceId}")
  public ResponseEntity<Void> killProcessInstance(@PathVariable Long processInstanceId) {
    processInstanceService.killProcessInstance(processInstanceId);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @PostMapping(value = "/{id}/amendment")
  public ResponseEntity<Void> startAmendment(@PathVariable Long id,
      @RequestBody ProcessObsoleteDto processObsoleteReq) {
    processObsoleteService.startObsoletes(id, processObsoleteReq);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @GetMapping(value = "{id}/obsolete-parameters")
  public ResponseEntity<ObsoleteParametersDto> getProcessInstanceObsoleteParameters(
      @PathVariable Long id) {
    return new ResponseEntity<>(
        processInstanceService.getProcessInstanceObsoleteParameters(id), HttpStatus.OK);
  }

}
