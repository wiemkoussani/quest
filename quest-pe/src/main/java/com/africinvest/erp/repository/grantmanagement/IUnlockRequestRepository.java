package com.africinvest.erp.repository.grantmanagement;

import com.africinvest.erp.domain.grantManagement.UnlockRequestHistory;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.stereotype.Repository;

@Repository
public interface IUnlockRequestRepository extends JpaRepository<UnlockRequestHistory, Long> {

  @NativeQuery("select * from unlock_request_history where id IN (select unlock_request_history_id from unlock_request_history__steps where steps_id IN (select grant_process_step_id from grant_process_step__tasks where tasks_id = ?1))")
  List<UnlockRequestHistory> findUnlockRequestByTaskId(Long id);

  @NativeQuery("select unlockRequestHistory_id from unlock_request_history__steps where steps_id = ?1")
  Long findUnlockRequestIdByStepId(Long id);

  @NativeQuery("select * from unlock_request_history where id in (select unlock_request_history_id from unlock_request_history__steps where steps_id = ?1)")
  UnlockRequestHistory findUnlockRequestByStepId(Long id);

  @NativeQuery("select * from unlock_request_history where id in(select unlockRequestHistory_id from fti_grant__unlock_request_history where fti_grant_id =?1)")
  List<UnlockRequestHistory> findByGrant_Id(Long id);

  @NativeQuery("select requestedStatus from unlock_request_history where id IN (select unlock_request_history_id from unlock_request_history__steps where steps_id IN (select grant_process_step_id from grant_process_step__tasks where tasks_id = ?1))")
  GrantStatusEnum findUnlockRequestHistoryStatusByTaskId(Long taskId);
}
