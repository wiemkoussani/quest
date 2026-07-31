package com.africinvest.erp.controller.process;

import com.africinvest.erp.dto.task.CheckListProcessTaskBodyDto;
import com.africinvest.erp.dto.task.TaskChecKlistDto;
import com.africinvest.erp.dto.task.ValidationCheckListProcessTaskBodyDto;
import com.africinvest.erp.dto.workflow.ValidationChecklistTaskResponseDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.service.process.IProcessChecklistTasksService;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/process/checklist-tasks")
public class ProcessChecklistTasksController {

  private final IProcessChecklistTasksService processChecklistTasksService;

  @PutMapping(value = "/validate")
  public ResponseEntity<Void> respondToProcessValidationChecklistTask(
      @RequestBody ValidationChecklistTaskResponseDto taskResponse) {
    processChecklistTasksService.respondToProcessValidationChecklistTask(taskResponse);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @GetMapping(value = "/validate/{id}")
  public ResponseEntity<ValidationCheckListProcessTaskBodyDto> getValidateChecklistProcessTaskBodyById(
      @PathVariable Long id) {
    return new ResponseEntity<>(
        processChecklistTasksService.getValidateChecklistProcessTaskBodyById(id),
        HttpStatus.OK);
  }

  @GetMapping(value = "/{id}")
  public ResponseEntity<CheckListProcessTaskBodyDto> getChecklistProcessTaskBodyById(@PathVariable Long id,
      Principal principal)
      throws UserNotFoundException, CompanyNotFoundException, DealNotFoundException {
    return new ResponseEntity<>(
        processChecklistTasksService.getChecklistProcessTaskBodyById(id, principal),
        HttpStatus.OK);
  }

  @PostMapping(value = "/{id}")
  public void respondChecklistTask(@RequestBody TaskChecKlistDto taskBody, @PathVariable() Long id)
      throws DealNotFoundException {
    processChecklistTasksService.respondChecklistTask(id, taskBody);
  }


  @PostMapping(value = "/checklist/{taskId}")
  public void saveChecklist(@RequestBody TaskChecKlistDto taskBody, @PathVariable() Long taskId)
      throws DealNotFoundException {
    processChecklistTasksService.saveChecklist(taskId, taskBody);
  }


}
