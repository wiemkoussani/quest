package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.workflow.ProcessArtifactDefinition;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface ProcessArtifactDefinitionRepository extends
    CrudRepository<ProcessArtifactDefinition, Long>,
    RevisionRepository<ProcessArtifactDefinition, Long, Integer> {

}
