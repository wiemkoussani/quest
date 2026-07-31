package com.africinvest.erp.repository.task;

import com.africinvest.erp.domain.task.MissionTask;
import com.africinvest.erp.domain.userManagement.AIUser;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface MissionTaskRepository extends CrudRepository<MissionTask, Long>,
    JpaSpecificationExecutor<MissionTask> {
  @Query("select task from  MissionTask as task where task.concernedUser.id = ?1 ")
  List<MissionTask> findByUser(Long userId);

  @Modifying
  @Query("update MissionTask task set task.seen = true where task.seen = false and task.concernedUser = ?1")
  void markSeenByUser(AIUser user);
}
