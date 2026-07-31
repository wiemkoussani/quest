package com.africinvest.erp.controller.deliverables;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deliverables.DeliverableTaskDispatchDetails;
import com.africinvest.erp.dto.deliverables.DeliverableTaskDto;
import com.africinvest.erp.dto.deliverables.DeliverableTaskHistoryDto;
import com.africinvest.erp.dto.deliverables.DeliverableTaskInstanceValidationStatusHistoryDto;
import com.africinvest.erp.enumerations.DeliverableTaskValidationTypeEnum;
import com.africinvest.erp.exception.DeliverableTaskNotFoundException;
import com.africinvest.erp.service.Deliverables.IDeliverablePeriodicTaskService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/tasks/periodic")
public class DeliverablePeriodicTasksController {

  private final IDeliverablePeriodicTaskService deliverablePeriodicTasksService;


  @GetMapping(value = "/users")
  public ResponseEntity<ResultListWrapper<DeliverableTaskDto>> getDeliverablePeriodicTasksByUser() {
    return new ResponseEntity<>(
        deliverablePeriodicTasksService.getDeliverablePeriodicTasksByUser(), HttpStatus.OK);
  }

  @GetMapping(value = "/validators/{taskId}")
  public ResponseEntity<DeliverableTaskDispatchDetails> getPeriodicTaskValidators(
      @PathVariable Long taskId) {
    return new ResponseEntity<>(deliverablePeriodicTasksService.getTaskDispatch(taskId), HttpStatus.OK);
  }

  @GetMapping(value = "/users/archived")
  public ResponseEntity<ResultListWrapper<DeliverableTaskDto>> getArchivedDeliverablePeriodicTasksByUser() {
    return new ResponseEntity<>(
        deliverablePeriodicTasksService.getArchivedDeliverablePeriodicTasksByUser(), HttpStatus.OK);
  }


  @DeleteMapping(value = "/{taskId}")
  public void deletePeriodicTask(@PathVariable Long taskId) {
    deliverablePeriodicTasksService.deletePeriodicTask(taskId);
  }

  @GetMapping(value = "/companies")
  public ResponseEntity<ResultListWrapper<DeliverableTaskDto>> getDeliverablePeriodicTasksByCompany() {
    return new ResponseEntity<>(deliverablePeriodicTasksService.getDeliverablePeriodicTasksByCompany(),
        HttpStatus.OK);
  }

  @GetMapping(value = "/companies/history")
  public ResponseEntity<ResultListWrapper<DeliverableTaskHistoryDto>> getDeliverablePeriodicTasksHistoryByCompany(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(deliverablePeriodicTasksService.getDeliverablePeriodicTasksHistoryByCompany(page, itemPerPage),
        HttpStatus.OK);
  }

  @GetMapping(value = "/companies/history/task-instance/{taskId}/details")
  public ResponseEntity<List<DeliverableTaskInstanceValidationStatusHistoryDto>> getDeliverablePeriodicTasksHistoryDetails(
      @PathVariable() Long taskId
  ) {
    return new ResponseEntity<>(deliverablePeriodicTasksService.getDeliverablePeriodicTasksHistoryDetails(taskId),
        HttpStatus.OK);
  }

  @GetMapping(value = "/companies/archived")
  public ResponseEntity<ResultListWrapper<DeliverableTaskDto>> getArchivedDeliverablePeriodicTasksByCompany() {
    return new ResponseEntity<>(
        deliverablePeriodicTasksService.getArchivedDeliverablePeriodicTasksByCompany(),
        HttpStatus.OK);
  }

  @GetMapping(value = "/users/archived/{taskId}")
  public ResponseEntity<DeliverableTaskDto> archiveDeliverablePeriodicTaskByUser(
      @PathVariable Long taskId,
      @RequestParam(name = "changeToCurrentTasks", required = false) Boolean changeToCurrentTasks,
      @RequestParam(name = "validationType", required = false) DeliverableTaskValidationTypeEnum deliverableTaskValidationType)
      throws DeliverableTaskNotFoundException {
    return new ResponseEntity<>(
        deliverablePeriodicTasksService.archiveDeliverablePeriodicTaskByUser(
            taskId, deliverableTaskValidationType, changeToCurrentTasks), HttpStatus.OK);
  }

  @GetMapping(value = "/companies/archived/{taskId}")
  public ResponseEntity<DeliverableTaskDto> archiveDeliverablePeriodicTaskByCompany(
      @PathVariable Long taskId) {
    return new ResponseEntity<>(
        deliverablePeriodicTasksService.archiveDeliverablePeriodicTaskByCompany(taskId), HttpStatus.OK);
  }

}
