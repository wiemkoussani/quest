package com.africinvest.erp.controller.mission;

import com.africinvest.erp.dto.task.ExpenseTaskDto;
import com.africinvest.erp.dto.task.MissionTaskDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.service.Commons.ITaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/erp/mission-requests")
@RequiredArgsConstructor
public class MissionRequestsTasksController {

  private final ITaskService taskService;

  @PostMapping(value = "/expense-tasks/{id}")
  public ResponseEntity<ExpenseTaskDto> saveExpenseTask(@RequestBody AIUserDto validator,
                                                        @PathVariable Long id) {
    return new ResponseEntity<>(taskService.saveExpenseTask(id, validator),
        HttpStatus.OK);

  }

  @PostMapping(value = "/tasks/{id}/submit")
  public ResponseEntity<MissionTaskDto> submitRequest(@RequestBody AIUserDto validator,
                                                      @PathVariable Long id) {
    return new ResponseEntity<>(taskService.submit(id, validator), HttpStatus.OK);

  }

  @DeleteMapping(value = "/tasks/{id}")
  public ResponseEntity<Void> deleteRequestTask(@PathVariable Long id) {
    try {
      taskService.deleteMissionRequestTask(id);
    } catch (Exception e) {
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }
    return new ResponseEntity<>(HttpStatus.OK);

  }
}
