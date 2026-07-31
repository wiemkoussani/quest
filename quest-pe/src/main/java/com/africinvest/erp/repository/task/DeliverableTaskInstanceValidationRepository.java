package com.africinvest.erp.repository.task;

import com.africinvest.erp.domain.task.DeliverableTaskInstanceValidation;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import java.util.Date;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

public interface DeliverableTaskInstanceValidationRepository
    extends CrudRepository<DeliverableTaskInstanceValidation, Long>,
    RevisionRepository<DeliverableTaskInstanceValidation, Long, Integer> {

  List<DeliverableTaskInstanceValidation> findByConcernedUserAndStatusAndArchivedByUsersNotContains(
      AIUser user, TaskStatusEnum status, AIUser usr);

  @Query("select count(*) from DeliverableTaskInstanceValidation  as task where task.status = :status AND task.concernedUser = :user  ")
  public long countByUser(@Param("user") AIUser user, @Param("status") TaskStatusEnum status);

  @Query("select task from DeliverableTaskInstanceValidation as task where task.status = :status AND task.concernedUser = :user  AND (:user IN elements(task.archivedByUsers))")
  public List<DeliverableTaskInstanceValidation> findArchivedTaskByUser(@Param("user") AIUser user,
      @Param("status") TaskStatusEnum status);

  @Query("select count(*) from DeliverableTaskInstanceValidation  as task where task.status = :status AND task.concernedUser = :user  AND (:user IN elements(task.archivedByUsers))")
  public long countArchivedTaskByUser(@Param("user") AIUser user,
      @Param("status") TaskStatusEnum status);

  public DeliverableTaskInstanceValidation findByDeliverableTaskInstanceId(Long id);

  @Query(value = "select task from DeliverableTaskInstanceValidation as task where task.concernedUser.id= ?1 and task.status = ?2")
  public List<DeliverableTaskInstanceValidation> findByValidatorIdAndStatusAndNotArchivedByUserId(
      Long assigneeId, TaskStatusEnum status);

  public List<DeliverableTaskInstanceValidation> findByConcernedUserAndStatusNotLike(
      AIUser validator, TaskStatusEnum status);

  public List<DeliverableTaskInstanceValidation> findByArchivedByUsersContainsAndStatusNotLike(
      AIUser archivedBy, TaskStatusEnum status);

  @Query(value = "select task from DeliverableTaskInstanceValidation as task  where task.concernedUser.id= ?1 and task.status = ?2 and task.creationDate >= ?3 and task.creationDate <= ?4")
  public List<DeliverableTaskInstanceValidation> findByValidatorIdAndStatusAndNotArchivedByUserIdAndCreationDateBetween(
      Long assigneeId, TaskStatusEnum status, Date startDate, Date endDate);

  @Modifying
  @Query(value = "update DeliverableTaskInstanceValidation as task set task.seen = true where ?1 = task.concernedUser.id")
  public void markTaskSeenByUser(Long assigneeId);

  Long countAllByConcernedUserIdAndSeenIsFalse(Long assigneeId);

}
