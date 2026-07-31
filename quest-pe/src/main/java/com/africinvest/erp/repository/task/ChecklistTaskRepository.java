package com.africinvest.erp.repository.task;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.ChecklistTask;
import com.africinvest.erp.domain.workflow.ProcessInstance;
import com.africinvest.erp.domain.workflow.ProcessInstanceReachedCheckList;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface ChecklistTaskRepository extends CrudRepository<ChecklistTask, Long>,
    RevisionRepository<ChecklistTask, Long, Integer> {

  @Transactional
  @Modifying
  @Query("delete from ChecklistTask c "
      + "where c.checklistData.id in ?1 "
      + "or c.savedChecklistData.id in ?1")
  int deleteByChecklistDataIdIn(Collection<Long> checklistDataIds);

  @Query("select task from ChecklistTask as task where task.concernedUser.concreteUser = ?1 and task.status = com.africinvest.erp.enumerations.TaskStatusEnum.NOT_ANSWERED and task.active = true and task.processInstanceReachedCheckList.processInstanceReachedStep.state = com.africinvest.erp.enumerations.ProcessInstanceStepStateEnum.PENDING")
  List<ChecklistTask> findActiveByUser(AIUser user);

  void deleteByProcessInstanceReachedCheckListAndStatus(
      ProcessInstanceReachedCheckList reachedCheckList,
      TaskStatusEnum status);

  @Query("select task from ChecklistTask as task where task.status = com.africinvest.erp.enumerations.TaskStatusEnum.NOT_ANSWERED and task.active = false and (task.processInstanceReachedCheckList.processInstanceReachedStep.processInstance = ?1)")
  List<ChecklistTask> findPausedByProcessInstance(ProcessInstance processInstance);

  @Modifying
  @Query("update ChecklistTask task set task.active = true where (task in (:taskList)) ")
  void resume(@Param("taskList") List<ChecklistTask> task);


  @Query("select task from ChecklistTask as task where task.status = com.africinvest.erp.enumerations.TaskStatusEnum.NOT_ANSWERED and task.active = true and (task.processInstanceReachedCheckList.processInstanceReachedStep.processInstance = ?1)")
  List<ChecklistTask> findActiveByProcessInstance(ProcessInstance processInstance);

  @Modifying
  @Query("update ChecklistTask task set task.active = false where (task in (:taskList)) ")
  void pause(@Param("taskList") List<ChecklistTask> task);


  @Query("select count(distinct reachedStep) from ChecklistTask as task join task.processInstanceReachedCheckList reachedChecklist join reachedChecklist.processInstanceReachedStep reachedStep where task.concernedUser.concreteUser = ?1 and task.seen = false")
  Long countNewTasks(AIUser aiUser);

  @Modifying
  @Query(value = "update ChecklistTask task set task.seen = true where task.seen = false and task.concernedUser in (select teamMemberInstance from TeamMemberInstance as teamMemberInstance where teamMemberInstance.concreteUser = ?1 )")
  void markSeenByUser(AIUser user);

  @Query("select clt.id from ChecklistTask clt where clt.processInstanceReachedCheckList.processInstanceReachedStep.processInstance in ?1 ")
  List<Long> getChecklistTaskByProcessInstance(List<ProcessInstance> processInstances);

  @Modifying
  @Query("delete from  ChecklistTask where id in ?1 ")
  void deleteAllByIds(List<Long> ids);
}
