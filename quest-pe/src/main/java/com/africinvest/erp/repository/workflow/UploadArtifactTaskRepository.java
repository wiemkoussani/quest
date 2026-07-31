package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.ProcessInstance;
import com.africinvest.erp.domain.workflow.ProcessInstanceReachedArtifact;
import com.africinvest.erp.domain.workflow.ProcessInstanceReachedStep;
import com.africinvest.erp.domain.workflow.UploadArtifactTask;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import java.util.Date;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

public interface UploadArtifactTaskRepository extends CrudRepository<UploadArtifactTask, Long>,
    RevisionRepository<UploadArtifactTask, Long, Integer> {

  @Query(
      "select task from UploadArtifactTask as task where (task.concernedUser.concreteUser = ?1 and task.delegated=false or (task.delegateUser=?1 and task.delegated =true))"
          +
          "and task.validationArtifactTasks is empty and task.processArtifactInstanceVersion is null and task.status = com.africinvest.erp.enumerations.TaskStatusEnum.NOT_ANSWERED"
          +
          " and task.active = true and task.processInstanceReachedArtifact.state = com.africinvest.erp.enumerations.ProcessInstanceArtifactStateEnum.PENDING")
  List<UploadArtifactTask> findActiveByUser(AIUser aiUser);

  @Query(
      "select task from UploadArtifactTask as task where (task.concernedUser.concreteUser = ?1 and task.delegated=false or (task.delegateUser=?1 and task.delegated =true))"
          +
          "and task.validationArtifactTasks is empty and task.processArtifactInstanceVersion is null and task.status = com.africinvest.erp.enumerations.TaskStatusEnum.NOT_ANSWERED"
          +
          " and task.active = true and task.processInstanceReachedArtifact.state = com.africinvest.erp.enumerations.ProcessInstanceArtifactStateEnum.PENDING "
          +
          "and task.processInstanceReachedArtifact.processInstanceReachedStep = ?2")
  List<UploadArtifactTask> findActiveByUserAndReachedStep(AIUser aiUser,
      ProcessInstanceReachedStep reachedStep);

  @Query("select task from UploadArtifactTask as task where (task.validationArtifactTasks) is empty and (task.status = com.africinvest.erp.enumerations.TaskStatusEnum.NOT_ANSWERED) and (task.active = true) and (task.processInstanceReachedArtifact.processInstanceReachedStep.processInstance = ?1)")
  List<UploadArtifactTask> findActiveByProcessInstance(ProcessInstance processInstance);

  @Query("select task from UploadArtifactTask as task where (task.validationArtifactTasks) is empty and (task.status = com.africinvest.erp.enumerations.TaskStatusEnum.NOT_ANSWERED) and (task.active = false) and (task.processInstanceReachedArtifact.processInstanceReachedStep.processInstance = ?1)")
  List<UploadArtifactTask> findPausedByProcessInstance(ProcessInstance processInstance);

  List<UploadArtifactTask> findAllByIdIn(List<Long> idList);

  @Modifying
  @Query("update UploadArtifactTask task set task.active = false where (task in (:taskList)) ")
  void pause(@Param("taskList") List<UploadArtifactTask> task);

  @Modifying
  @Query("update UploadArtifactTask task set task.active = true where (task in (:taskList)) ")
  void resume(@Param("taskList") List<UploadArtifactTask> task);

  void deleteByProcessInstanceReachedArtifactAndStatus(
      ProcessInstanceReachedArtifact processInstanceReachedArtifact,
      TaskStatusEnum status);

  @Modifying
  @Query(value = "update UploadArtifactTask task set task.seen = true where task.seen = false and task.concernedUser in (select teamMemberInstance from TeamMemberInstance as teamMemberInstance where teamMemberInstance.concreteUser = ?1 )")
  void markSeenByUser(AIUser user);

  @Query("select count(distinct reachedStep) from UploadArtifactTask as task join task.processInstanceReachedArtifact reachedArtifact join reachedArtifact.processInstanceReachedStep reachedStep where task.concernedUser.concreteUser = ?1 and task.seen = false")
  Long countNewTasks(AIUser aiUser);

  @Modifying
  @Query(value = "update UploadArtifactTask task set task.delegateUser = null where task.delegateUser = ?1")
  void updateByDelegateUser(AIUser user);

  public List<UploadArtifactTask> findByArchivedByUsersContainsAndStatusNotLike(AIUser user,
      TaskStatusEnum status);

  @Query(
      "select task from UploadArtifactTask as task where (task.concernedUser.concreteUser = ?1 and task.delegated=false or (task.delegateUser=?1 and task.delegated =true))"
          +
          "and task.validationArtifactTasks is empty and task.processArtifactInstanceVersion is null and task.status = com.africinvest.erp.enumerations.TaskStatusEnum.NOT_ANSWERED"
          +
          " and task.active = true and task.creationDate >= ?2 and task.creationDate <= ?3 and task.processInstanceReachedArtifact.state = com.africinvest.erp.enumerations.ProcessInstanceArtifactStateEnum.PENDING")
  List<UploadArtifactTask> findActiveByUserAndCreationDateBetween(AIUser aiUser, Date startDate,
      Date endDate);

  @Modifying
  @Query("update UploadArtifactTask set active = false where id in ?1 ")
  void detachFromDeal(List<Long> ids);

  @Query("select uat.id from UploadArtifactTask uat where uat.processInstanceReachedArtifact.processInstanceReachedStep.processInstance in ?1 ")
  List<Long> getUploadArtifactTaskByProcessInstance(List<ProcessInstance> processInstances);
}
