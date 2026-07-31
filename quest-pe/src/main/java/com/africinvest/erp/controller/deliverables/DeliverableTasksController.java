package com.africinvest.erp.controller.deliverables;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deliverables.*;
import com.africinvest.erp.dto.fundRaising.EventCalendarDto;
import com.africinvest.erp.dto.task.DelegationTaskDto;
import com.africinvest.erp.dto.task.DeliverableTaskDetailsDto;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.service.Commons.ITaskService;
import com.africinvest.erp.service.Deliverables.IDeliverableTaskInstanceService;
import com.africinvest.erp.service.Deliverables.IDelivrableTaskService;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/tasks")
public class DeliverableTasksController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final IDelivrableTaskService deliverableTasksService;
  private final IDeliverableTaskInstanceService deliverableTaskInstanceService;
  private final ITaskService taskService;

  @PostMapping(value = "/profiles/companies-and-users")
  public ResponseEntity<ExcludedUsersAndCompanies> getCompaniesAndUsersByProfile(
      @RequestBody ExcludedUsersAndCompaniesProfiles excludedProfiles) {
    return new ResponseEntity<>(deliverableTasksService.getCompaniesAndUsersByProfile(
        excludedProfiles.getCompanyProfileDtoList(), excludedProfiles.getUserProfileDtoList()),
        HttpStatus.OK);
  }

  @GetMapping(value = "/count")
  public ResponseEntity<Long> getNewTasksCount() {
    return new ResponseEntity<>(taskService.getNewTasksCount(), HttpStatus.OK);
  }

  @PatchMapping(value = "/mark-seen")
  public ResponseEntity<Void> markTaskAsSeen() {
    taskService.markTasksAsSeen();
    return new ResponseEntity<>(HttpStatus.OK);
  }


  @PostMapping("/all")
  public ResponseEntity<ResultListWrapper<DeliverableTaskRequestDto>> getDeliverableTasksPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestBody DeliverableTaskFilterDto deliverableTaskFilterDto) {
    return new ResponseEntity<>(deliverableTasksService.getDeliverableTasksPage(page, itemPerPage, deliverableTaskFilterDto),
        HttpStatus.OK);
  }

  @PostMapping()
  public DeliverableTaskRequestDto saveTask(@RequestBody DeliverableTaskRequestDto task) {
    return deliverableTasksService.saveTask(task);
  }

  @DeleteMapping(value = "/{id}")
  public void deleteTask(@PathVariable Long id) {
    deliverableTasksService.deleteTask(id);
  }


  @GetMapping(value = "/disable/{id}")
  public ResponseEntity setDeliverableTaskDisabledStatus(@PathVariable Long id) {
    try {
      deliverableTasksService.setDeliverableTaskDisabledStatus(id);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (DeliverableTaskNotFound e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping(value = "/validate")
  public void validateTask(
      @RequestBody DeliverableTaskDispatchDetails deliverableTaskDispatchDetails) {
    deliverableTasksService.validateTask(deliverableTaskDispatchDetails);
  }


  @PostMapping(value = "/submit/{taskInstanceId}")
  public ResponseEntity submitTask(@PathVariable Long taskInstanceId) {
    try {
      deliverableTaskInstanceService.submitTask(taskInstanceId);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (TaskValidatedException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }

  }


  @PostMapping(value = "/reject")
  public ResponseEntity rejectTask(@RequestBody DeliverableTaskInstanceRejectedDto deliverableTaskInstanceRejectedDto) {
    deliverableTaskInstanceService.rejectTask(deliverableTaskInstanceRejectedDto);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @PostMapping(value = "/terminate/{taskId}")
  public ResponseEntity<String> terminateTask(@PathVariable Long taskId,
      @RequestParam(name = "overwriteConflicts", required = false, defaultValue = "0") int overwriteConflicts) {
    try {
      deliverableTaskInstanceService.terminateTask(taskId, overwriteConflicts);
    } catch (DeliverableConflictFoundException e) {
      return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_ACCEPTABLE);
    }
    return new ResponseEntity<>(HttpStatus.OK);
  }


  @GetMapping(value = "/event/calendar")
  public ResponseEntity<List<EventCalendarDto>> getEventAlerts(
      @RequestParam(name = "startDate", required = true) String startDate,
      @RequestParam(name = "endDate", required = true) String endDate) {
    return new ResponseEntity<>(
        taskService.getTasksBetweenDates(new Date(Long.valueOf(startDate)),
            new Date(Long.valueOf(endDate))),
        HttpStatus.OK);
  }


  @PostMapping(value = "/delegate")
  public ResponseEntity<?> forwardTask(@RequestBody DelegationTaskDto delegationTask) {

    try {
      taskService.forwardTask(delegationTask);
    } catch (UserNotFoundException | ValidationRequestNotFoundException |
             MoreInformationRequestNotFoundException |
             ManualTaskNotFoundException | DeliverableTaskNotFoundException e) {
      logger.error("An error occurred", e);
    }
    return new ResponseEntity<>(HttpStatus.OK);

  }

  @GetMapping(value = "/details/{id}")
  public ResponseEntity<DeliverableTaskDetailsDto> getTaskDetails(@PathVariable() Long id) {
    return new ResponseEntity<>(deliverableTasksService.getTaskDetails(id), HttpStatus.OK);
  }

  @PostMapping(value = "/check-creation-task")
  public ResponseEntity<Boolean> checkCreationTask(@RequestBody DeliverableTaskRequestDto task) {
    return new ResponseEntity<>(deliverableTasksService.checkCreationTask(task), HttpStatus.OK);
  }

}
