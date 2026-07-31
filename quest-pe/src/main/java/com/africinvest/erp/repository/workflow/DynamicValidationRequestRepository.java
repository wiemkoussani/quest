package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.DynamicStatusModificationRequest;
import com.africinvest.erp.domain.workflow.DynamicValidationRequest;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;

import java.util.Date;
import java.util.List;

public interface DynamicValidationRequestRepository extends
        GenericDeleteRepository<DynamicValidationRequest, Long> {

    List<DynamicValidationRequest> findByValidatorIdAndStatusAndHasMoreInformationRequestFalseOrderByCreationDateDesc(
            Long validatorId, TaskStatusEnum status);

    void deleteByDynamicStatusModificationRequest(
            DynamicStatusModificationRequest dynamicStatusModificationRequest);

    Long countByDynamicStatusModificationRequestIdAndStatus(Long dynamicStatusModificationRequestId,
                                                            TaskStatusEnum status);

    @Modifying
    @NativeQuery("delete from dynamic_validation_request where workflowInstance_id = ?1")
    void deleteByWorkflowInstance(Long workflowInstanceId);

    Long countByValidatorAndStatusAndHasMoreInformationRequestFalseAndArchivedFalseOrderByCreationDateDesc(
            AIUser user,
            TaskStatusEnum status);

    List<DynamicValidationRequest> findByStatusAndDynamicStatusModificationRequestId(
            TaskStatusEnum status, Long smrId);

    List<DynamicValidationRequest> findByWorkflowInstance_DynamicLifeCycle_DealIdAndValidatorAndStatus(
            Long dealId,
            AIUser user, TaskStatusEnum status);

    void deleteByDynamicStatusModificationRequestIn(List<DynamicStatusModificationRequest> smrList);

    Long countAllBySeenIsFalseAndValidator(AIUser user);

    @Modifying
    @Query(value = "update DynamicValidationRequest request set request.seen = true where request.seen = false and request.validator = ?1")
    void markSeenByUser(AIUser user);

    List<DynamicValidationRequest> findByValidatorIdAndStatusAndHasMoreInformationRequestFalseAndCreationDateBetween(
            Long validatorId, TaskStatusEnum status, Date startDate, Date endDate);

    List<DynamicValidationRequest> findByValidatorAndStatusNotLike(AIUser user,
                                                                   TaskStatusEnum status);

    List<DynamicValidationRequest> findAllByRequestedStatusId(Long id);
}
