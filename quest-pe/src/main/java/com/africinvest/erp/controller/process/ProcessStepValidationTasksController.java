package com.africinvest.erp.controller.process;

import com.africinvest.erp.dto.task.ValidationStepTaskBodyDto;
import com.africinvest.erp.dto.task.ValidationStepTaskDto;
import com.africinvest.erp.dto.task.ValidationStepTaskResponseDto;
import com.africinvest.erp.service.process.IProcessStepValidationTasksService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/process/step-validation-tasks")
public class ProcessStepValidationTasksController {

  private final IProcessStepValidationTasksService processStepValidationTasksService;


  @GetMapping(value = "/headers")
  public ResponseEntity<List<ValidationStepTaskDto>> getProcessValidationStepTasksHeaderByUser() {
    return new ResponseEntity<>(
        processStepValidationTasksService.getProcessValidationStepTasksHeaderByUser(), HttpStatus.OK);
  }


  @PutMapping()
  public ResponseEntity<Void> respondToProcessStepValidationTask(
      @RequestBody ValidationStepTaskResponseDto taskResponse) {
    processStepValidationTasksService.respondToProcessStepValidationTask(taskResponse);
    return new ResponseEntity<>(HttpStatus.OK);
  }


  @GetMapping(value = "/{id}")
  public ResponseEntity<ValidationStepTaskBodyDto> getStepValidationTaskBodyById(@PathVariable Long id) {
    return new ResponseEntity<>(
        processStepValidationTasksService.getStepValidationTaskBodyById(id),
        HttpStatus.OK);
  }
}
