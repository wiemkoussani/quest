package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.DynamicMoreInformationRequest;
import com.africinvest.erp.domain.workflow.DynamicStatusModificationRequest;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import java.util.Date;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

public interface DynamicMoreInformationRequestRepository extends
    CrudRepository<DynamicMoreInformationRequest, Long> {

  List<DynamicMoreInformationRequest> findByConcernedAndAnswerIsNull(AIUser user);

  List<DynamicMoreInformationRequest> findByCreatedByAndAnswerIsNotNullAndCurrentMoreInformationRequestTrueAndDynamicValidationRequestStatus(
      AIUser user, TaskStatusEnum taskStatus);

  List<DynamicMoreInformationRequest> findByConcernedAndAnswerIsNotNull(AIUser concerneduser);

  void deleteByDynamicValidationRequestDynamicStatusModificationRequest(
      DynamicStatusModificationRequest dynamicStatusModificationRequest);

  @Modifying
  @NativeQuery("delete dynamic_more_information_request from dynamic_more_information_request left join dynamic_validation_request on dynamic_more_information_request.dynamicValidationRequest_id = dynamic_validation_request.id where workflowInstance_id = ?1")
  void deleteByWorkflowInstance(Long workflowInstanceId);

  Long countByCreatedByAndCurrentMoreInformationRequestTrueAndDynamicValidationRequestStatusAndArchivedFalseOrderByCreationDateDesc(
      AIUser user, TaskStatusEnum taskStatus);

  void deleteByDynamicValidationRequest_DynamicStatusModificationRequestIn(
      List<DynamicStatusModificationRequest> smrList);

  Long countAllBySeenIsFalseAndConcerned(AIUser user);

  @Modifying
  @Query(value = "update DynamicMoreInformationRequest request set request.seen = true where request.seen = false and request.concerned = ?1")
  void markSeenByUser(AIUser user);

  List<DynamicMoreInformationRequest> findByConcernedAndAnswerIsNullAndCreationDateBetween(
      AIUser user,
      Date startDate, Date endDate);

  List<DynamicMoreInformationRequest> findByCreatedByAndAnswerIsNotNullAndCurrentMoreInformationRequestTrueAndDynamicValidationRequestStatusAndCreationDateBetween(
      AIUser user, TaskStatusEnum taskStatus, Date startDate, Date endDate);

}
