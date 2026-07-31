package com.africinvest.erp.repository.task;

import com.africinvest.erp.domain.task.DelegationTask;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.List;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DelegationTaskRepository extends CrudRepository<DelegationTask, Long> {

  List<DelegationTask> findBySender(AIUser user);

  List<DelegationTask> findByDelegate(AIUser user);
}
