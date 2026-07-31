package com.africinvest.integration.affinity;

import com.africinvest.erp.exception.DealLifeCycleNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.exception.WorkflowDefinitionIsNotComplete;
import java.lang.reflect.InvocationTargetException;
import java.security.Principal;
import java.util.List;
import java.util.Map;

public interface IAffinityIntegrationService {

  List<FailedTasksDto> getFailedTasks() throws InvocationTargetException, IllegalAccessException;

  public void getTasks()
      throws NoSuchMethodException, IllegalAccessException, InvocationTargetException, WorkflowDefinitionIsNotComplete,
      UserNotFoundException, DealNotFoundException, DealLifeCycleNotFoundException;

  public Map<String, Object> retryFailedTask(FailedTasksDto failedTaskDto)
      throws InvocationTargetException, IllegalAccessException,
      UserNotFoundException, DealNotFoundException, DealLifeCycleNotFoundException, WorkflowDefinitionIsNotComplete;


  List<AffinityUserDto> getAffinityUsers();

  public AffinityUserDto saveUser(AffinityUserDto user);

  public List<AffinityUserDto> saveUsers(List<AffinityUserDto> users);

  public void deleteAffinityUser(Long id);

  List<FailedTasksDto> getFailedWorkflowTasks(Principal principal)
      throws InvocationTargetException, IllegalAccessException, UserNotFoundException;
}
