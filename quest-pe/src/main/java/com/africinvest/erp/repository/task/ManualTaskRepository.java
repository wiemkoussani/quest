package com.africinvest.erp.repository.task;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.task.ManualTask;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.SpecificTaskTypeEnum;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Date;
import java.util.List;

@Repository
public interface ManualTaskRepository extends GenericDeleteRepository<ManualTask, Long>,
        JpaSpecificationExecutor<ManualTask> {

    public List<ManualTask> findByAssigneesContainsAndStatus(AIUser assignee, TaskStatusEnum status);

    @Query(value = "select task from ManualTask as task join task.assignees u where u.id = ?1 and task.status = ?2")
    public List<ManualTask> findByAssigneeIdAndStatus(Long assigneeId, TaskStatusEnum status);

    @Query(value = "select task from ManualTask as task join task.assignees u where u.id = ?1 and task.status = ?2 and task.creationDate >= ?3 and task.creationDate <= ?4")
    public List<ManualTask> findByAssigneeIdAndStatusAndCreationDateBetween(Long assigneeId,
                                                                            TaskStatusEnum status, Date startDate, Date endDate);

    public List<ManualTask> findByAssigneesAndStatusNotLike(AIUser assignee, TaskStatusEnum status);

    @Modifying
    @Query(value = "update ManualTask set status = com.africinvest.erp.enumerations.TaskStatusEnum.VALIDATED, relatedEntity = NULL where specificType = ?2 and relatedEntity = ?1")
    public void validateDuplicateDeleteTasks(AfricinvestEntity entity, SpecificTaskTypeEnum taskType);

    public ManualTask findByRelatedEntityAndCreatedByAndStatusAndSpecificType(
            AfricinvestEntity entity, AIUser user,
            TaskStatusEnum status, SpecificTaskTypeEnum taskType);

    @Modifying
    @Query(value = "update ManualTask set status = com.africinvest.erp.enumerations.TaskStatusEnum.VALIDATED, relatedDeal = NULL where specificType = ?2 and relatedDeal = ?1")
    public void validateDuplicateDealDeleteTasks(Deal deal, SpecificTaskTypeEnum taskType);

    public ManualTask findByRelatedDealAndCreatedByAndStatusAndSpecificType(Deal deal, AIUser user,
                                                                            TaskStatusEnum status, SpecificTaskTypeEnum taskType);

    @Modifying
    @Query(value = "update ManualTask set status = com.africinvest.erp.enumerations.TaskStatusEnum.VALIDATED, relatedDocument = NULL where specificType = ?2 and relatedDocument = ?1")
    public void validateDuplicateDealDocumentDeleteTasks(Document document,
                                                         SpecificTaskTypeEnum taskType);

    public ManualTask findByRelatedDocumentAndCreatedByAndStatusAndSpecificType(Document document,
                                                                                AIUser user,
                                                                                TaskStatusEnum status, SpecificTaskTypeEnum taskType);

    @Modifying
    @Query(value = "update ManualTask set status = com.africinvest.erp.enumerations.TaskStatusEnum.VALIDATED, relatedEntity = NULL where specificType = ?2 and relatedEntity = ?1")
    public void validateDuplicateAccessRightTasks(AfricinvestEntity entity,
                                                  SpecificTaskTypeEnum taskType);

    @Modifying
    @Query(value = "update ManualTask set status = com.africinvest.erp.enumerations.TaskStatusEnum.VALIDATED, relatedDeal = NULL where specificType = ?2 and relatedDeal = ?1")
    public void validateDuplicateDealTasks(Deal deal, SpecificTaskTypeEnum taskType);

    List<ManualTask> findByCreatedBy(AIUser user);

    @Modifying
    @Query(value = "update ManualTask set relatedDeal = NULL where relatedDeal.id = ?1")
    void deleteByDeal(Long id);


    @Query("select manualTask.id from ManualTask manualTask where manualTask.followUp.id in ?1")
    List<Long> findByFollowUp_IdIn(Collection<Long> ids);

    void deleteByIdIn(Collection<Long> ids);

    @Modifying
    @Query(value = "delete from MANUALTASK_ASSIGNEES where ASSIGNEE_ID = ?1", nativeQuery = true)
    void deleteUserAssignments(Long userId);

}
