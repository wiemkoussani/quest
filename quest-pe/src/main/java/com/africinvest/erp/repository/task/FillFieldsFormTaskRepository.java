package com.africinvest.erp.repository.task;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.FillFieldsFormTask;
import com.africinvest.erp.domain.workflow.ProcessInstance;
import com.africinvest.erp.domain.workflow.ProcessInstanceReachedFieldsForm;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

public interface FillFieldsFormTaskRepository extends CrudRepository<FillFieldsFormTask, Long>,
    RevisionRepository<FillFieldsFormTask, Long, Integer> {

  @Query("select task from FillFieldsFormTask as task where task.concernedUser.concreteUser = ?1 and task.status = com.africinvest.erp.enumerations.TaskStatusEnum.NOT_ANSWERED and task.active = true and task.processInstanceFieldsForm.processInstanceReachedStep.state = com.africinvest.erp.enumerations.ProcessInstanceStepStateEnum.PENDING")
  List<FillFieldsFormTask> findActiveByUser(AIUser user);

  void deleteByProcessInstanceFieldsFormAndStatus(
      ProcessInstanceReachedFieldsForm processInstanceReachedFieldsForm,
      TaskStatusEnum status);

  @Query("select task from FillFieldsFormTask as task where task.status = com.africinvest.erp.enumerations.TaskStatusEnum.NOT_ANSWERED and task.active = false and (task.processInstanceFieldsForm.processInstanceReachedStep.processInstance = ?1)")
  List<FillFieldsFormTask> findPausedByProcessInstance(ProcessInstance processInstance);

  @Modifying
  @Query("update FillFieldsFormTask task set task.active = true where (task in (:taskList)) ")
  void resume(@Param("taskList") List<FillFieldsFormTask> task);


  @Query("select task from FillFieldsFormTask as task where task.status = com.africinvest.erp.enumerations.TaskStatusEnum.NOT_ANSWERED and task.active = true and (task.processInstanceFieldsForm.processInstanceReachedStep.processInstance = ?1)")
  List<FillFieldsFormTask> findActiveByProcessInstance(ProcessInstance processInstance);

  @Modifying
  @Query("update FillFieldsFormTask task set task.active = false where (task in (:taskList)) ")
  void pause(@Param("taskList") List<FillFieldsFormTask> task);


  @Query("select count(distinct reachedStep) from FillFieldsFormTask as task join task.processInstanceFieldsForm reachedForm join reachedForm.processInstanceReachedStep reachedStep where task.concernedUser.concreteUser = ?1 and task.seen = false")
  Long countNewTasks(AIUser aiUser);

  @Modifying
  @Query(value = "update FillFieldsFormTask task set task.seen = true where task.seen = false and task.concernedUser in (select teamMemberInstance from TeamMemberInstance as teamMemberInstance where teamMemberInstance.concreteUser = ?1 )")
  void markSeenByUser(AIUser user);

  @Query("select fft.id from FillFieldsFormTask fft where fft.processInstanceFieldsForm.processInstanceReachedStep.processInstance in ?1 ")
  List<Long> getFillFieldsFormTaskByProcessInstance(List<ProcessInstance> processInstances);


  @Modifying
  @Query("delete from FillFieldsFormTask  where id in ?1 ")
  void deleteAllByIds(List<Long> ids);

}
