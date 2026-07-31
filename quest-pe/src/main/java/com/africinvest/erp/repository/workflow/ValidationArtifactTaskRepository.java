package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.ProcessInstance;
import com.africinvest.erp.domain.workflow.ValidationArtifactTask;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import java.util.Date;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

public interface ValidationArtifactTaskRepository extends
    CrudRepository<ValidationArtifactTask, Long>,
    RevisionRepository<ValidationArtifactTask, Long, Integer> {

  @Query("select task from ValidationArtifactTask as task where task.concernedUser.concreteUser = ?1 and task.status = com.africinvest.erp.enumerations.TaskStatusEnum.NOT_ANSWERED and task.active = true and task.uploadArtifactTask.processInstanceReachedArtifact.state = com.africinvest.erp.enumerations.ProcessInstanceArtifactStateEnum.PENDING")
  List<ValidationArtifactTask> findActiveByUser(AIUser user);

  @Query("select task from ValidationArtifactTask as task where task.status = com.africinvest.erp.enumerations.TaskStatusEnum.NOT_ANSWERED and task.active = true and (task.uploadArtifactTask.processInstanceReachedArtifact.processInstanceReachedStep.processInstance = ?1)")
  List<ValidationArtifactTask> findActiveByProcessInstance(ProcessInstance processInstance);

  @Query("select task from ValidationArtifactTask as task where task.status = com.africinvest.erp.enumerations.TaskStatusEnum.NOT_ANSWERED and task.active = false and (task.uploadArtifactTask.processInstanceReachedArtifact.processInstanceReachedStep.processInstance = ?1)")
  List<ValidationArtifactTask> findPausedByProcessInstance(ProcessInstance processInstance);

  @Modifying
  @Query("update ValidationArtifactTask task set task.active = false where (task in (:taskList)) ")
  void pause(@Param("taskList") List<ValidationArtifactTask> task);

  @Modifying
  @Query("update ValidationArtifactTask task set task.active = true where (task in (:taskList)) ")
  void resume(@Param("taskList") List<ValidationArtifactTask> task);

  @Modifying
  @Query("update ValidationArtifactTask task set task.seen = true where task.seen = false and task.concernedUser in (select teamMemberInstance from TeamMemberInstance as teamMemberInstance where teamMemberInstance.concreteUser = ?1 )")
  void markSeenByUser(AIUser user);

  Long countAllBySeenIsFalseAndConcernedUser_ConcreteUser(AIUser user);

  @Modifying
  @Query(value = "update ValidationArtifactTask task set task.delegateUser = null where task.delegateUser = ?1")
  void updateByDelegateUser(AIUser user);

  public List<ValidationArtifactTask> findByArchivedByUsersContainsAndStatusNotLike(AIUser user,
      TaskStatusEnum status);

  @Query("select task from ValidationArtifactTask as task where task.concernedUser.concreteUser = ?1 and task.creationDate >= ?2 and task.creationDate <= ?3 and task.status = com.africinvest.erp.enumerations.TaskStatusEnum.NOT_ANSWERED and task.active = true and task.uploadArtifactTask.processInstanceReachedArtifact.state = com.africinvest.erp.enumerations.ProcessInstanceArtifactStateEnum.PENDING")
  List<ValidationArtifactTask> findActiveByUserAndCreationDateBetween(AIUser user, Date startDate,
      Date endDate);

  @Modifying
  @Query("update ValidationArtifactTask task set task.active = false where task.id in ?1 ")
  void detachFromDeal(List<Long> ids);

  @Query("select vat.id from ValidationArtifactTask vat where vat.uploadArtifactTask.processInstanceReachedArtifact.processInstanceReachedStep.processInstance in ?1 ")
  List<Long> getValidationArtifactTaskByDeal(List<ProcessInstance> processInstances);
}
