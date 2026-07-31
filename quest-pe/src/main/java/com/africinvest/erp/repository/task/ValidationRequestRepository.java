package com.africinvest.erp.repository.task;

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
public interface ValidationRequestRepository extends CrudRepository<ValidationRequest, Long> {

  @Query(
      "select count(req.id) from ValidationRequest req where req.validator = ?1 and req.validated is Null and req.hasMoreInformationRequest = false "
          + " and (req.archived = false or req.archived is Null) ")
  public Long countByValidatorAndValidatedIsNullAndHasMoreInformationRequestFalseAndArchivedFalseOrderByDateDesc(
      AIUser validator);

  public List<ValidationRequest> findByProcessDealIdAndValidatorAndValidatedIsNull(Long id,
      AIUser user);

  public Long countByStatusModificationRequestIdAndValidatedIsNull(Long id);

  @Modifying
  public void deleteByStatusModificationRequest(StatusModificationRequest request);

  @Modifying
  @NativeQuery("delete from validation_request where process_id = ?1")
  public void deleteByProcess(Long processId);

  public List<ValidationRequest> findByStatusModificationRequest(
      StatusModificationRequest statusModificationRequest);

  @Modifying
  @NativeQuery("update validation_request set applicant_id = null,validator_id = null where applicant_id = ?1 OR validator_id = ?1")
  public void updateOnUserDelete(Long userId);
}
