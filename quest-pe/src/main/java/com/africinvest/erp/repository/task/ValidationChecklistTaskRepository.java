package com.africinvest.erp.repository.task;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.ProcessInstance;
import com.africinvest.erp.domain.workflow.ValidationChecklistTask;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

public interface ValidationChecklistTaskRepository extends
    CrudRepository<ValidationChecklistTask, Long>,
    RevisionRepository<ValidationChecklistTask, Long, Integer> {

  @Query("select task from  ValidationChecklistTask as task where task.concernedUser.concreteUser = ?1 and task.status = com.africinvest.erp.enumerations.TaskStatusEnum.NOT_ANSWERED and task.active = true and task.checklistTask.processInstanceReachedCheckList.processInstanceReachedStep.state = com.africinvest.erp.enumerations.ProcessInstanceStepStateEnum.PENDING")
  List<ValidationChecklistTask> findActiveByUser(AIUser user);

  @Modifying
  @Query("update ValidationChecklistTask task set task.active = true where (task in (:taskList)) ")
  void resume(@Param("taskList") List<ValidationChecklistTask> task);

  @Query("select task from ValidationChecklistTask as task where task.status = com.africinvest.erp.enumerations.TaskStatusEnum.NOT_ANSWERED and task.active = false and (task.checklistTask.processInstanceReachedCheckList.processInstanceReachedStep.processInstance = ?1)")
  List<ValidationChecklistTask> findPausedByProcessInstance(ProcessInstance processInstance);

  @Query("select task from ValidationChecklistTask as task where task.status = com.africinvest.erp.enumerations.TaskStatusEnum.NOT_ANSWERED and task.active = true and (task.checklistTask.processInstanceReachedCheckList.processInstanceReachedStep.processInstance = ?1)")
  List<ValidationChecklistTask> findActiveByProcessInstance(ProcessInstance processInstance);

  @Modifying
  @Query("update ValidationChecklistTask task set task.active = false where (task in (:taskList)) ")
  void pause(@Param("taskList") List<ValidationChecklistTask> task);

  Long countAllBySeenIsFalseAndConcernedUser_ConcreteUser(AIUser user);

  @Modifying
  @Query("update ValidationChecklistTask task set task.seen = true where task.seen = false and task.concernedUser in (select teamMemberInstance from TeamMemberInstance as teamMemberInstance where teamMemberInstance.concreteUser = ?1 )")
  void markSeenByUser(AIUser user);


  @Query("select vclt.id from ValidationChecklistTask vclt where vclt.checklistTask.processInstanceReachedCheckList.processInstanceReachedStep.processInstance in ?1 ")
  List<Long> getValidationChecklistTaskByDeal(List<ProcessInstance> processInstances);

  @Modifying
  @Query("delete from  ValidationChecklistTask where id in ?1 ")
  void deleteAllByIds(List<Long> ids);
}
