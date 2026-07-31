package com.africinvest.erp.controller.deliverables;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.task.ManualTaskDto;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.service.Deliverables.IDeliverableManualTaskService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/tasks/manual-tasks")
public class DeliverableManualTaskController {

  private final IDeliverableManualTaskService deliverableManualTaskService;


  @PostMapping()
  public ResponseEntity<ManualTaskDto> saveManualTask(@RequestBody ManualTaskDto task) {
    ResponseEntity<ManualTaskDto> manualTaskDto = null;
    if (task != null) {
      manualTaskDto = new ResponseEntity<>(deliverableManualTaskService.saveManualTask(task),
          HttpStatus.CREATED);
    }
    return manualTaskDto;
  }

  @RequestMapping()
  public ResponseEntity<ResultListWrapper<ManualTaskDto>> getManualTaskPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "ASC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestParam(name = "followUpId", required = false) Long followUpId) {

    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        deliverableManualTaskService.getManualTasksPage(pageRequest, specificationConfig, followUpId), HttpStatus.OK);

  }

  @RequestMapping(value = "/inbox")
  public ResponseEntity<List<ManualTaskDto>> getManualTaskPage() {
    List<ManualTaskDto> manualTaskDtos = deliverableManualTaskService.getInboxManualTasks();
    return new ResponseEntity<>(manualTaskDtos, HttpStatus.OK);
  }

  @GetMapping(value = "/validate/{taskId}")
  public ResponseEntity<?> validateManualTask(@PathVariable Long taskId) {
    try {
      deliverableManualTaskService.validateManualTask(taskId);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (OperationNotAuthorizedException | DocumentNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    } catch (UserNotFoundException | ValidationRequestNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (TaskValidatedException e) {
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }
  }

  @GetMapping(value = "/reject/{taskId}")
  public ResponseEntity<?> rejectManualTask(@PathVariable Long taskId) {
    try {
      deliverableManualTaskService.rejectManualTask(taskId);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (OperationNotAuthorizedException e) {
      return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    } catch (UserNotFoundException | ValidationRequestNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping(value = "/archive/{taskId}")
  public ResponseEntity<?> archiveManualTask(@PathVariable Long taskId,
      @RequestParam(name = "changeToCurrentTasks", required = false) Boolean changeToCurrentTasks) {
    try {
      deliverableManualTaskService.archiveManualTask(taskId, changeToCurrentTasks);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (OperationNotAuthorizedException e) {
      return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    } catch (UserNotFoundException | ValidationRequestNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }
}
