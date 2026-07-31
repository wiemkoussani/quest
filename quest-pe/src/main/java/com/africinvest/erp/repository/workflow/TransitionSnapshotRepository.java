package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.workflow.TransitionSnapshot;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface TransitionSnapshotRepository extends CrudRepository<TransitionSnapshot, Long>,
    RevisionRepository<TransitionSnapshot, Long, Integer> {

  TransitionSnapshot findFirst1ByOrderByCreationDateDesc();
}
