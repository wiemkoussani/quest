package com.africinvest.erp.repository.task;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.task.DeliverableTaskInstance;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;

public interface DeliverableTaskInstanceRepository extends
    CrudRepository<DeliverableTaskInstance, Long>,
    RevisionRepository<DeliverableTaskInstance, Long, Integer> {

  @Query("select task from DeliverableTaskInstance as task where task.status = :status AND (:user IN elements(task.userValidators)) AND (:user IN elements(task.archivedByUsers))")
  public List<DeliverableTaskInstance> findArchivedTaskByUser(@Param("user") AIUser user,
      @Param("status") TaskStatusEnum status);

  @Query("select count(*) from DeliverableTaskInstance  as task where task.status = :status AND (:user IN elements(task.userValidators)) AND (:user NOT IN elements(task.archivedByUsers))")
  public long countByUser(@Param("user") AIUser user, @Param("status") TaskStatusEnum status);

  @Query("select count(*) from DeliverableTaskInstance  as task where task.status = :status AND (:user IN elements(task.userValidators)) AND (:user IN elements(task.archivedByUsers))")
  public long countArchivedTaskByUser(@Param("user") AIUser user,
      @Param("status") TaskStatusEnum status);

  List<DeliverableTaskInstance> findAllByUserValidatorsContainingAndStatusAndArchivedByUsersNotContains(
      AIUser user,
      TaskStatusEnum status, AIUser usr);

  List<DeliverableTaskInstance> findAllByCompanyValidatorAndStatusIn(Company company,
      List<TaskStatusEnum> status);


  @Query("select deliverableTaskInstance from DeliverableTaskInstance as deliverableTaskInstance  where deliverableTaskInstance.sicarCompany = ?1 and deliverableTaskInstance.status in ?2")
  List<DeliverableTaskInstance> findAllBySicarCompanyAndStatusIn(Company sicar,
      List<TaskStatusEnum> status);

  @Query(value = "select task from DeliverableTaskInstance as task join task.userValidators u where u.id = ?1 and task.status = ?2")
  public List<DeliverableTaskInstance> findByValidatorIdAndStatusAndNotArchivedByUserId(
      Long assigneeId, TaskStatusEnum status);

  @Query(value = "select task from DeliverableTaskInstance as task join task.userValidators u where u.id = ?1 and task.status = ?2 and task.creationDate >= ?3 and task.creationDate <= ?4")
  public List<DeliverableTaskInstance> findByValidatorIdAndStatusAndNotArchivedByUserIdAndCreationDateBetween(
      Long assigneeId, TaskStatusEnum status, Date startDate, Date endDate);

  @Query("select count(*) from DeliverableTaskInstance  as task where task.status = ?2 AND task.companyValidator = ?1 and task.archivedTaskForCompany = false")
  public long countByCompany(@Param("company") Company company,
      @Param("status") TaskStatusEnum status);

  // @Query("select count(*) from DeliverableTaskInstance as task where
  // task.validated = false AND (:company IN elements(task.companyValidators)) AND
  // task.rejected = false AND (:company IN elements(task.archivedByCompanies))")
  // public long countArchivedTaskByCompany(@Param("company") Company company);

  List<DeliverableTaskInstance> findByUserValidatorsContainsAndStatusNotLike(AIUser validator,
      TaskStatusEnum status);

  List<DeliverableTaskInstance> findByArchivedByUsersContainsAndStatusNotLike(AIUser archivedBy,
      TaskStatusEnum status);

  @Modifying
  @Query(value = "update DeliverableTaskInstance as task set task.seen = true where ?1 in elements(task.userValidators)")
  public void markTaskSeenByUser(AIUser user);

  Long countAllByUserValidatorsContainsAndSeenIsFalse(AIUser user);

  Page<DeliverableTaskInstance> findAllBySicarCompanyAndStatusInOrderByIdDesc(Company sicar, List<TaskStatusEnum> status,
      Pageable pageable);

  Page<DeliverableTaskInstance> findAllByCompanyValidatorAndStatusInOrderByIdDesc(Company company, List<TaskStatusEnum> status,
      Pageable pageable);

  void deleteByCompanyValidator_Id(Long id);

  @Modifying
  @Query("update DeliverableTaskInstance set sicarCompany = null where sicarCompany.id =?1")
  void dissociateTaskBySicarCompanyId(Long id);

}
