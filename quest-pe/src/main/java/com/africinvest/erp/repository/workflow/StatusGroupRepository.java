package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.workflow.StatusGroup;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StatusGroupRepository extends CrudRepository<StatusGroup, Long>,
    RevisionRepository<StatusGroup, Long, Integer> {

}
