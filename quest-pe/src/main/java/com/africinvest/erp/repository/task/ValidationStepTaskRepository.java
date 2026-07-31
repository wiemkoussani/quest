package com.africinvest.erp.repository.task;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.ProcessInstance;
import com.africinvest.erp.domain.workflow.ValidationStepTask;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import java.util.Date;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

public interface ValidationStepTaskRepository extends CrudRepository<ValidationStepTask, Long>,
    RevisionRepository<ValidationStepTask, Long, Integer> {

  @Query("select task from ValidationStepTask as task where task.validator.concreteUser = ?1 and task.status = com.africinvest.erp.enumerations.TaskStatusEnum.NOT_ANSWERED and task.active = true and task.processInstanceReachedStep.state = com.africinvest.erp.enumerations.ProcessInstanceStepStateEnum.PENDING")
  List<ValidationStepTask> findActiveByUser(AIUser user);

  @Query("select task from ValidationStepTask as task where task.status = com.africinvest.erp.enumerations.TaskStatusEnum.NOT_ANSWERED and task.active = true and (task.processInstanceReachedStep.processInstance = ?1)")
  List<ValidationStepTask> findActiveByProcessInstance(ProcessInstance processInstance);

  @Query("select task from ValidationStepTask as task where task.status = com.africinvest.erp.enumerations.TaskStatusEnum.NOT_ANSWERED and task.active = false and (task.processInstanceReachedStep.processInstance = ?1)")
  List<ValidationStepTask> findPausedByProcessInstance(ProcessInstance processInstance);

  @Modifying
  @Query("update ValidationStepTask task set task.active = false where (task in (:taskList)) ")
  void pause(@Param("taskList") List<ValidationStepTask> task);

  @Modifying
  @Query("update ValidationStepTask task set task.active = true where (task in (:taskList)) ")
  void resume(@Param("taskList") List<ValidationStepTask> task);

  @Modifying
  @Query(value = "update ValidationStepTask task set task.seen = true where task.seen = false and task.validator in (select teamMemberInstance from TeamMemberInstance as teamMemberInstance where teamMemberInstance.concreteUser = ?1 )")
  void markSeenByUser(AIUser user);

  Long countAllBySeenIsFalseAndValidator_ConcreteUser(AIUser user);

  @Modifying
  @Query(value = "update ValidationStepTask task set task.delegateUser = null where task.delegateUser = ?1")
  void updateByDelegateUser(AIUser user);

  public List<ValidationStepTask> findByArchivedByUsersContainsAndStatusNotLike(AIUser user,
      TaskStatusEnum status);

  @Query("select task from ValidationStepTask as task where task.validator.concreteUser = ?1 and task.creationDate >= ?2 and task.creationDate <= ?3 and task.status = com.africinvest.erp.enumerations.TaskStatusEnum.NOT_ANSWERED and task.active = true and task.processInstanceReachedStep.state = com.africinvest.erp.enumerations.ProcessInstanceStepStateEnum.PENDING")
  List<ValidationStepTask> findActiveByUserAndCreationDateBetween(AIUser user, Date startDate,
      Date endDate);

  @Modifying
  @Query("update ValidationStepTask set active = false where id in ?1")
  void detachFromDeal(List<Long> ids);

  @Query("select vst.id from ValidationStepTask as vst  where vst.processInstanceReachedStep.processInstance in ?1")
  List<Long> getValidationStepTaskByProcessInstance(List<ProcessInstance> processInstances);
}
