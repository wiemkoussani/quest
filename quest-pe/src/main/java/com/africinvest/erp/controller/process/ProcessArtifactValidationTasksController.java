package com.africinvest.erp.controller.process;

import com.africinvest.erp.dto.workflow.ValidationArtifactTaskBodyDto;
import com.africinvest.erp.dto.workflow.ValidationArtifactTaskDto;
import com.africinvest.erp.dto.workflow.ValidationArtifactTaskResponseDto;
import com.africinvest.erp.service.process.IProcessArtifactValidationTasksService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/process/artifact-validation-tasks")
public class ProcessArtifactValidationTasksController {

  private final IProcessArtifactValidationTasksService processArtifactValidationTasksService;


  @GetMapping(value = "/headers")
  public ResponseEntity<List<ValidationArtifactTaskDto>> getProcessValidationArtifactTasksHeaderByUser() {
    return new ResponseEntity<>(
        processArtifactValidationTasksService.getProcessValidationArtifactTasksHeaderByUser(), HttpStatus.OK);
  }

  @PutMapping()
  public ResponseEntity<Void> respondToProcessValidationArtifactTask(
      @RequestBody ValidationArtifactTaskResponseDto taskResponse) {
    processArtifactValidationTasksService.respondToProcessValidationArtifactTask(taskResponse);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @GetMapping(value = "/{id}")
  public ResponseEntity<ValidationArtifactTaskBodyDto> getArtifactValidationTaskBodyById(
      @PathVariable Long id) {
    return new ResponseEntity<>(
        processArtifactValidationTasksService.getArtifactValidationTaskBodyById(id), HttpStatus.OK);
  }
}
