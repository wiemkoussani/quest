package com.africinvest.erp.repository.grantmanagement;

import com.africinvest.erp.domain.grantManagement.FtiGrant;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantTypeEnum;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.stereotype.Repository;

@Repository
public interface GrantRepository extends JpaRepository<FtiGrant, Long> {

  List<FtiGrant> findAllByOrderByIdDesc();

  FtiGrant findFtiGrantById(Long id);

  Page<FtiGrant> findAll(Specification spec, Pageable pageable);

  Long count(Specification spec);

  List<FtiGrant> findByProject_Id(Long projectId);

  List<FtiGrant> findByPromoter_Id(Long promoterId);

  List<FtiGrant> findByStatusOrderByIdDesc(GrantStatusEnum status);

  @NativeQuery("select benefitGrantDecisionNumber  from fti_grant  where id IN (select fti_grant_id from fti_grant__unlock_request_history where unlockRequestHistory_id IN (select unlock_request_history_id from unlock_request_history__steps where steps_id IN (select grant_process_step_id from grant_process_step__tasks where tasks_id = ?1)))")
  String findBenefitGrantDecisionNumberByUnlockRequestHistory_Steps_Tasks_Id(Long id);

  @NativeQuery("SELECT *, 0 AS clazz_ from fti_grant INNER JOIN fti_grant__unlock_request_history ON fti_grant.id = fti_grant__unlock_request_history.fti_grant_id  INNER JOIN unlock_request_history__steps ON unlock_request_history__steps.unlock_request_history_id = fti_grant__unlock_request_history.unlockRequestHistory_id INNER JOIN grant_process_step__tasks ON unlock_request_history__steps.steps_id = grant_process_step__tasks.grant_process_step_id where grant_process_step__tasks.tasks_id = ?1")
  List<FtiGrant> findGrantFromTaskId(Long id);

  Optional<FtiGrant> findByFolderNameAndBenefitGrantDecisionNumberAndBenefitName(String grantCode, String benefitDecisionNumber,
      GrantTypeEnum benefitName);

  @NativeQuery("select *, 0 AS clazz_ from fti_grant where id in(select fti_grant_id from fti_grant__unlock_request_history where unlockRequestHistory_id= ?1)")
  FtiGrant findGrantByUnlockRequestId(Long id);

  @NativeQuery("SELECT finishDays FROM fti_grant__finish_days WHERE fti_grant_id = ?1")
  Set<Date> findFinishDaysById(Long id);

  @NativeQuery("SELECT firstRequestInitiationDays FROM fti_grant__first_request_initiation_days WHERE fti_grant_id = ?1")
  Set<Date> findFirstRequestInitiationDaysById(Long id);

  @NativeQuery("SELECT secondRequestInitiationDays FROM fti_grant__second_request_initiation_days WHERE fti_grant_id = ?1")
  Set<Date> findSecondRequestInitiationDaysById(Long id);

  List<FtiGrant> findByBenefitGrantDecisionNumber(String benefitDecisionNumber);
}
