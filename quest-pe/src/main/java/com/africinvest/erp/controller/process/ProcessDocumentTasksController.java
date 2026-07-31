package com.africinvest.erp.controller.process;

import com.africinvest.erp.dto.process.UpdateDocumentTaskDto;
import com.africinvest.erp.service.process.IProcessDocumentTasksService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/process/document-tasks")
public class ProcessDocumentTasksController {

  private final IProcessDocumentTasksService processDocumentTasksService;


  @GetMapping(value = "/headers")
  public ResponseEntity<List<UpdateDocumentTaskDto>> getProcessUpdateDocumentHeadersByUser() {
    return new ResponseEntity<>(
        processDocumentTasksService.getProcessUpdateDocumentHeadersByUser(), HttpStatus.OK);
  }


  @PostMapping(value = "/{id}")
  public ResponseEntity<Void> respondToUpdateDocumentTask(
      @PathVariable Long id, @RequestBody boolean taskResponse) {
    processDocumentTasksService.respondToUpdateDocumentTask(id, taskResponse);
    return new ResponseEntity<>(HttpStatus.OK);
  }


  @GetMapping(value = "/validate/{id}")
  public ResponseEntity<UpdateDocumentTaskDto> getUpdateDocumentTaskBodyById(
      @PathVariable Long id) {
    return new ResponseEntity<>(
        processDocumentTasksService.getUpdateDocumentTaskBodyById(id), HttpStatus.OK);
  }


  @DeleteMapping(value = "/{id}")
  public ResponseEntity<Void> removeUpdateDocumentTask(@PathVariable Long id) {
    processDocumentTasksService.removeUpdateDocumentTask(id);
    return new ResponseEntity<>(HttpStatus.OK);
  }


}
