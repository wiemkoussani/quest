package com.africinvest.erp.controller.commons;

import com.africinvest.erp.dto.task.TaskDto;
import com.africinvest.erp.enumerations.SpecificTaskTypeEnum;
import com.africinvest.erp.exception.TaskNotFoundException;
import com.africinvest.erp.service.Commons.IGlobalTaskService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/global-tasks")
public class TaskController {

  private final IGlobalTaskService globalTaskService;


  @GetMapping()
  public ResponseEntity<List<TaskDto>> getGlobalTasks() {
    return new ResponseEntity<>(globalTaskService.getAllTasks(), HttpStatus.OK);
  }

  @GetMapping(value = "/archive/{taskId}")
  public ResponseEntity<TaskDto> archiveDeliverablePeriodicTaskByUser(@PathVariable Long taskId,
      @RequestParam(name = "changeToCurrentTasks", required = false) Boolean changeToCurrentTasks,
      @RequestParam(name = "specificType") SpecificTaskTypeEnum taskType)
      throws TaskNotFoundException {
    return new ResponseEntity<>(
        globalTaskService.archiveTaskByUser(taskId, taskType, changeToCurrentTasks), HttpStatus.OK);
  }

  @GetMapping(value = "/details/{taskId}")
  public ResponseEntity<TaskDto> getTaskDetails(@PathVariable Long taskId,
      @RequestParam(name = "specificType") SpecificTaskTypeEnum taskType) {
    return new ResponseEntity<>(globalTaskService.getTaskDetails(taskId, taskType), HttpStatus.OK);
  }

  @PutMapping(value = "/{taskId}")
  public ResponseEntity<Void> changeUpdateTaskMode(@PathVariable Long taskId) {
    globalTaskService.changeUpdateTaskActive(taskId);
    return new ResponseEntity<>(HttpStatus.OK);
  }


}
