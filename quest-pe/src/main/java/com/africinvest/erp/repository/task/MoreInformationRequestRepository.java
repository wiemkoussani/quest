package com.africinvest.erp.repository.task;

import com.africinvest.erp.domain.task.MoreInformationRequest;
import com.africinvest.erp.domain.task.ValidationRequest;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.StatusModificationRequest;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MoreInformationRequestRepository extends
    CrudRepository<MoreInformationRequest, Long> {

  @Query(
      "select count(mir.id) from MoreInformationRequest mir where ((mir.applicant = ?1 and mir.answer is Not Null and mir.currentMoreInformationRequest=true and mir.validationRequest.validated is Null) "
          + "or (mir.concerned = ?1 and mir.answer is Null )) and (mir.archived is Null or mir.archived=false)")
  Long countByApplicantAndCurrentMoreInformationRequestTrueAndValidationRequestValidatedIsNullAndArchivedFalseOrderByDateDesc(
      AIUser user);

  void deleteByValidationRequestStatusModificationRequest(StatusModificationRequest request);

  List<MoreInformationRequest> findByValidationRequest(ValidationRequest validationRequest);

  @Modifying
  @NativeQuery("delete more_information_request from more_information_request left join validation_request on more_information_request.validationRequest_id = validation_request.id where process_id = ?1")
  public void deleteByProcess(Long processId);

  @Modifying
  @NativeQuery("update more_information_request set applicant_id = null,concerned_id = null where applicant_id = ?1 OR concerned_id = ?1")
  public void updateApplicantOnUserDelete(Long userId);
}
