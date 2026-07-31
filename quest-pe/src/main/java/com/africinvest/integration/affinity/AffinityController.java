package com.africinvest.integration.affinity;

import com.africinvest.erp.exception.DealLifeCycleNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.exception.WorkflowDefinitionIsNotComplete;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.lang.reflect.InvocationTargetException;
import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/integration/affinity")
public class AffinityController {

  private final IAffinityIntegrationService affinityIntegrationService;

  public AffinityController(IAffinityIntegrationService affinityIntegrationService) {
    this.affinityIntegrationService = affinityIntegrationService;
  }

  @GetMapping(value = "/tasks/failed")
  public ResponseEntity<List<FailedTasksDto>> getFailedTasks()
      throws InvocationTargetException, IllegalAccessException {
    return new ResponseEntity<>(
        affinityIntegrationService.getFailedTasks(), HttpStatus.OK);
  }

  @GetMapping(value = "/tasks/workflow/failed")
  public ResponseEntity<List<FailedTasksDto>> getFailedWorkflowTasks(Principal principal)
      throws InvocationTargetException, IllegalAccessException, UserNotFoundException {
    return new ResponseEntity<>(
        affinityIntegrationService.getFailedWorkflowTasks(principal), HttpStatus.OK);
  }

  @PostMapping(value = "/tasks/failed/retry/")
  public ResponseEntity<Map<String, Object>> retryFailedTask(
      @RequestBody FailedTasksDto failedTaskDto)
      throws UserNotFoundException, DealNotFoundException, IllegalAccessException, DealLifeCycleNotFoundException,
      InvocationTargetException, WorkflowDefinitionIsNotComplete {
    return new ResponseEntity<>(
        affinityIntegrationService.retryFailedTask(failedTaskDto), HttpStatus.OK);
  }

  @GetMapping(value = "/users")
  public ResponseEntity<List<AffinityUserDto>> getAffinityUsers() {
    return new ResponseEntity<>(
        affinityIntegrationService.getAffinityUsers(), HttpStatus.OK);
  }

  @PostMapping(value = "/users")
  public ResponseEntity<AffinityUserDto> saveAffinityUser(@RequestBody AffinityUserDto user) {
    ResponseEntity<AffinityUserDto> newUser = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    if (user != null) {
      newUser = new ResponseEntity<>(affinityIntegrationService.saveUser(user),
          HttpStatus.CREATED);

    }
    return newUser;
  }

  @PostMapping(value = "/users/list")
  public ResponseEntity<List<AffinityUserDto>> saveAffinityUser(
      @RequestBody List<AffinityUserDto> users) {
    ResponseEntity<List<AffinityUserDto>> newUsers = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    if (users != null) {
      newUsers = new ResponseEntity<>(
          affinityIntegrationService.saveUsers(users),
          HttpStatus.CREATED);

    }
    return newUsers;
  }

  @DeleteMapping(value = "/{affinityUserId}")
  public void deleteAffinityUser(@PathVariable Long affinityUserId) {
    affinityIntegrationService.deleteAffinityUser(affinityUserId);
  }
}
