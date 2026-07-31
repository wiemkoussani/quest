package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.workflow.ProcessStepDefinition;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface ProcessStepDefinitionRepository extends
    CrudRepository<ProcessStepDefinition, Long>,
    RevisionRepository<ProcessStepDefinition, Long, Integer> {

}
