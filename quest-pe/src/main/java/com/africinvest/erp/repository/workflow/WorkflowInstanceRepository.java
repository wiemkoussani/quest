package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.workflow.WorkflowInstance;
import java.util.List;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface WorkflowInstanceRepository extends CrudRepository<WorkflowInstance, Long>,
    RevisionRepository<WorkflowInstance, Long, Integer> {

  List<WorkflowInstance> findByCurrentStatus_Id(Long id);
}
