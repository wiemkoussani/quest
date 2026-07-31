package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.ProcessInstance;
import com.africinvest.erp.domain.workflow.ValidationFieldsFormTask;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ValidationFieldsFormTaskRepository extends
    CrudRepository<ValidationFieldsFormTask, Long>,
    RevisionRepository<ValidationFieldsFormTask, Long, Integer> {

  @Query("select task from ValidationFieldsFormTask as task where task.concernedUser.concreteUser = ?1 and task.status = com.africinvest.erp.enumerations.TaskStatusEnum.NOT_ANSWERED and task.active = true and task.fieldsFormTask.processInstanceFieldsForm.processInstanceReachedStep.state = com.africinvest.erp.enumerations.ProcessInstanceStepStateEnum.PENDING")
  List<ValidationFieldsFormTask> findActiveByUser(AIUser user);

  @Modifying
  @Query("update ValidationFieldsFormTask task set task.active = true where (task in (:taskList)) ")
  void resume(@Param("taskList") List<ValidationFieldsFormTask> task);

  @Query("select task from ValidationFieldsFormTask as task where task.status = com.africinvest.erp.enumerations.TaskStatusEnum.NOT_ANSWERED and task.active = false and (task.fieldsFormTask.processInstanceFieldsForm.processInstanceReachedStep.processInstance = ?1)")
  List<ValidationFieldsFormTask> findPausedByProcessInstance(ProcessInstance processInstance);

  @Query("select task from ValidationFieldsFormTask as task where task.status = com.africinvest.erp.enumerations.TaskStatusEnum.NOT_ANSWERED and task.active = true and (task.fieldsFormTask.processInstanceFieldsForm.processInstanceReachedStep.processInstance = ?1)")
  List<ValidationFieldsFormTask> findActiveByProcessInstance(ProcessInstance processInstance);

  @Modifying
  @Query("update ValidationFieldsFormTask task set task.active = false where (task in (:taskList)) ")
  void pause(@Param("taskList") List<ValidationFieldsFormTask> task);


  Long countAllBySeenIsFalseAndConcernedUser_ConcreteUser(AIUser user);

  @Modifying
  @Query("update ValidationFieldsFormTask task set task.seen = true where task.seen = false and task.concernedUser in (select teamMemberInstance from TeamMemberInstance as teamMemberInstance where teamMemberInstance.concreteUser = ?1 )")
  void markSeenByUser(AIUser user);

  @Query("select vfft.id from ValidationFieldsFormTask vfft where vfft.fieldsFormTask.processInstanceFieldsForm.processInstanceReachedStep.processInstance in ?1 ")
  List<Long> getValidationFieldsFormTaskByDeal(List<ProcessInstance> processInstances);

  @Modifying
  @Query("delete from  ValidationFieldsFormTask where id in ?1 ")
  void deleteAllByIds(List<Long> ids);
}
