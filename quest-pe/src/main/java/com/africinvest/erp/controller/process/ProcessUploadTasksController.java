package com.africinvest.erp.controller.process;

import com.africinvest.erp.dto.process.UploadArtifactTaskGroupHeaderDto;
import com.africinvest.erp.dto.workflow.ProcessLaunchedInstanceDto;
import com.africinvest.erp.dto.workflow.UploadArtifactTaskDto;
import com.africinvest.erp.dto.workflow.UploadArtifactTaskGroupDto;
import com.africinvest.erp.service.process.IProcessUploadTasksService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/process/upload-tasks")
public class ProcessUploadTasksController {

  private final IProcessUploadTasksService processUploadTasksService;


  @GetMapping(value = "/headers")
  public ResponseEntity<List<UploadArtifactTaskGroupHeaderDto>> getProcessUploadTasksHeaderByUser() {
    return new ResponseEntity<>(
        processUploadTasksService.getProcessUploadTasksHeaderByUser(), HttpStatus.OK);
  }

  @PostMapping(value = "/process-step")
  public ResponseEntity<UploadArtifactTaskGroupDto> getProcessUploadTaskBodyByIdList(
      @RequestBody List<Long> loadTasksIds) {
    return new ResponseEntity<>(
        processUploadTasksService.getProcessUploadTaskBodyByIdList(loadTasksIds), HttpStatus.OK);
  }

  @GetMapping(value = "/{id}/steps-state")
  public ResponseEntity<ProcessLaunchedInstanceDto> getProcessStepsStateByUploadTaskId(
      @PathVariable Long id) {
    return new ResponseEntity<>(
        processUploadTasksService.getProcessStepsStateByUploadTaskId(id), HttpStatus.OK);
  }

  @PutMapping()
  public ResponseEntity<Void> respondUploadArtifactTask(
      @RequestBody UploadArtifactTaskDto uploadArtifactTaskDto) {
    processUploadTasksService.respondUploadArtifactTask(uploadArtifactTaskDto);
    return new ResponseEntity<>(HttpStatus.OK);
  }
}
