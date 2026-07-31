package com.africinvest.integration.affinity;

import java.util.List;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AffinityTaskRepository extends CrudRepository<AffinityTask, Long> {

  List<AffinityTask> findAffinityTaskByStateOrderByDateDesc(TaskStateEnum state);

  List<AffinityTask> findAffinityTaskByStateAndFieldNameOrderByDateDesc(TaskStateEnum state,
      String fieldName);

}
