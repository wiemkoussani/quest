package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.workflow.ProcessArtifactInstanceVersion;
import com.africinvest.erp.domain.workflow.ProcessInstanceReachedArtifact;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProcessInstanceReachedArtifactRepository extends
    CrudRepository<ProcessInstanceReachedArtifact, Long>,
    RevisionRepository<ProcessInstanceReachedArtifact, Long, Integer> {

  @Query("select processInstanceReachedArtifact from ProcessInstanceReachedArtifact as processInstanceReachedArtifact where (?1) in elements(processInstanceReachedArtifact.validatedVersions)")
  ProcessInstanceReachedArtifact findByVersion(ProcessArtifactInstanceVersion version);
}
