package com.africinvest.erp.service.impl.Commons;

import com.africinvest.erp.domain.task.Task;
import com.africinvest.erp.dto.commons.TaskRetrievalDependencies;
import com.africinvest.erp.enumerations.GenericTaskTypeEnum;
import com.africinvest.erp.enumerations.SpecificTaskTypeEnum;
import java.io.Serial;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ForkJoinTask;
import java.util.concurrent.RecursiveTask;
import java.util.stream.Collectors;

public class TaskRetrieval extends RecursiveTask<List<Task>> {

  @Serial
  private static final long serialVersionUID = 5754751528129827950L;

  private TaskRetrievalDependencies dependencies;

  private SpecificTaskTypeEnum specificType;

  public TaskRetrieval(TaskRetrievalDependencies deps) {
    this.dependencies = deps;
  }

  public TaskRetrieval(SpecificTaskTypeEnum specificType, TaskRetrievalDependencies deps) {
    this.specificType = specificType;
    this.dependencies = deps;
  }

  @Override
  protected List<Task> compute() {
    if (specificType == null) {
      List<TaskRetrieval> tasks = createSubtasksFromGenericType();
      return ForkJoinTask.invokeAll(tasks).stream().flatMap(task -> task.join().stream())
          .collect(Collectors.toList());
    } else {
      return this.dependencies.getGlobalTaskService()
          .getAllTasksByTypeAndUser(specificType, this.dependencies.getCurrentUser());
    }

  }

  private List<TaskRetrieval> createSubtasksFromGenericType() {
    List<TaskRetrieval> subTasks = new ArrayList<>();
    if (this.dependencies.getGenericType().equals(GenericTaskTypeEnum.ALL)) {
      Arrays.stream(GenericTaskTypeEnum.values())
          .filter(type -> !type.equals(GenericTaskTypeEnum.ALL))
          .forEach(type ->
              subTasks.add(new TaskRetrieval(
                  new TaskRetrievalDependencies(type, this.dependencies.getGlobalTaskService(),
                      this.dependencies.getCurrentUser()))));
    } else {
      if (this.dependencies.getGenericType().equals(GenericTaskTypeEnum.MANUAL_TASK)) {
        subTasks.add(new TaskRetrieval(SpecificTaskTypeEnum.MANUAL, this.dependencies));
      } else {
        Arrays.stream(SpecificTaskTypeEnum.values())
            .filter(type -> type.getGenericType().equals(this.dependencies.getGenericType()))
            .forEach(type ->
                subTasks.add(new TaskRetrieval(type, this.dependencies)));
      }
    }
    return subTasks;
  }

}
