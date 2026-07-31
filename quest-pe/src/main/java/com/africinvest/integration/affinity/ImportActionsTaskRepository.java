package com.africinvest.integration.affinity;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ImportActionsTaskRepository extends CrudRepository<ImportActionsTask, Long> {

  @Query("select task from ImportActionsTask as task where lastReceivedId=(select Max(lastReceivedId) from ImportActionsTask )")
  ImportActionsTask findLastTask();

  @Query("select Max(lastReceivedId) from ImportActionsTask")
  Long getMaxLastReceivedId();
}
