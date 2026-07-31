package com.africinvest.erp.repository.grantmanagement;

import com.africinvest.erp.domain.grantManagement.GrantTask;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.SpecificTaskTypeEnum;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface GrantTaskRepository extends JpaRepository<GrantTask, Long> {

  List<GrantTask> findByConcernedUser_IdAndSpecificTypeAndStatus(Long id, SpecificTaskTypeEnum type, TaskStatusEnum status);

  @NativeQuery("select requestedStatus from unlock_request_history where id IN (select unlock_request_history_id from unlock_request_history__steps where steps_id IN (select grant_process_step_id from grant_process_step__tasks where tasks_id = ?1))")
  int findUnlockRequestStatusByTaskId(Long id);


  @NativeQuery("select name from grant_process_step where id IN (select steps_id from unlock_request_history__steps where steps_id IN (select grant_process_step_id from grant_process_step__tasks where tasks_id = ?1))")
  int findStepNameByTaskId(Long id);

  @NativeQuery("select id from grant_process_step where id IN (select steps_id from unlock_request_history__steps where steps_id IN (select grant_process_step_id from grant_process_step__tasks where tasks_id = ?1))")
  Long findStepIdByTaskId(Long id);

  Long countAllBySeenIsFalseAndConcernedUser(AIUser user);

  @Modifying
  @Query("update GrantTask task set task.seen = true where task.seen = false and task.concernedUser = ?1")
  void markSeenByUser(AIUser user);
}
