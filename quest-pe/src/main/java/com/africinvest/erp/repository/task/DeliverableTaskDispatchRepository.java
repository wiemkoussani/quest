package com.africinvest.erp.repository.task;

import com.africinvest.erp.domain.task.DeliverableTaskDispatch;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

public interface DeliverableTaskDispatchRepository extends
    CrudRepository<DeliverableTaskDispatch, Long>,
    RevisionRepository<DeliverableTaskDispatch, Long, Integer> {

  List<DeliverableTaskDispatch> findByTaskOwnersContainsAndStatusAndArchivedByUsersNotContains(
      AIUser user,
      TaskStatusEnum taskStatus, AIUser user2);

  @Query(value = "select task from DeliverableTaskDispatch as task join task.taskOwners u  where u.id = ?1 and task.status = ?2")
  public List<DeliverableTaskDispatch> findByTaskOwnerIdAndStatusAndNotArchivedByUserId(
      Long assigneeId, TaskStatusEnum status);

  @Query(value = "select task from DeliverableTaskDispatch as task join task.taskOwners u  where u.id = ?1 and task.status = ?2 and task.creationDate >= ?3 and task.creationDate <= ?4")
  public List<DeliverableTaskDispatch> findByTaskOwnerIdAndStatusAndNotArchivedByUserIdAndCreationDateBetween(
      Long assigneeId, TaskStatusEnum status, Date startDate, Date endDate);

  @Query("select count(*) from DeliverableTaskDispatch  as task where task.status = :status AND (:user IN elements(task.taskOwners)) AND (:user NOT IN elements(task.archivedByUsers))")
  public long countByUser(@Param("user") AIUser user, @Param("status") TaskStatusEnum status);

  @Query("select task from DeliverableTaskDispatch as task where task.status = :status AND (:user IN elements(task.taskOwners)) AND (:user IN elements(task.archivedByUsers))")
  public List<DeliverableTaskDispatch> findArchivedTaskByUser(@Param("user") AIUser user,
      @Param("status") TaskStatusEnum status);

  @Query("select count(*) from DeliverableTaskDispatch  as task where task.status = :status AND (:user IN elements(task.taskOwners)) AND (:user IN elements(task.archivedByUsers))")
  public long countArchivedTaskByUser(@Param("user") AIUser user,
      @Param("status") TaskStatusEnum status);

  public List<DeliverableTaskDispatch> findByUsersValidatorsContainsAndStatusNotLike(
      AIUser validator, TaskStatusEnum status);

  public List<DeliverableTaskDispatch> findByArchivedByUsersContainsAndStatusNotLike(
      AIUser archivedBy, TaskStatusEnum status);

  public List<DeliverableTaskDispatch> findByTaskOwnersContainsAndStatusNotLike(AIUser taskOwner,
      TaskStatusEnum status);

  Long countAllByTaskOwnersContainsAndSeenIsFalse(AIUser taskOwner);

  @Modifying
  @Query(value = "update DeliverableTaskDispatch as task set task.seen = true where ?1 in elements(task.taskOwners)")
  public void markTaskSeenByUser(AIUser user);

  @NativeQuery("select TASK_ID from TaskDispatch_CompaniesValidators where COMPANY_ID =?1")
  List<Long> findByCompanyValidatorId(Long id);

  @Modifying
  @NativeQuery("delete from TaskDispatch_CompaniesValidators where COMPANY_ID =?1")
  void deleteCompaniesValidatorsByCompanyId(Long companyId);

  @Query("select t.id from DeliverableTaskDispatch t where t.companiesValidators is empty and t.id in ?1")
  List<Long> findOrphanedTasks(@Param("ids") List<Long> ids);

  void deleteByIdIn(Collection<Long> ids);

  @Modifying
  @NativeQuery("delete from DeliverableTaskDispatch_Template where user_Profile_Id =?1")
  void deleteDeliverableTaskDispatchTemplate(Long templateId);

  @NativeQuery("select task_id from DeliverableTaskDispatch_Template where user_Profile_Id =?1")
  List<Long> findByTemplateId(Long id);

  @Query("select t.id from DeliverableTaskDispatch t where t.templateList is empty and t.id in ?1")
  List<Long> findOrphanedTemplateTasks(@Param("ids") List<Long> ids);

  void deleteByDeliverableTaskRequest_Id(Long id);

}
