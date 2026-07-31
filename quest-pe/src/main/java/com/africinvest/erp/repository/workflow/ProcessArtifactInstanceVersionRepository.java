package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.workflow.ProcessArtifactInstanceVersion;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface ProcessArtifactInstanceVersionRepository extends
    CrudRepository<ProcessArtifactInstanceVersion, Long>,
    RevisionRepository<ProcessArtifactInstanceVersion, Long, Integer> {

  @Query("select v.documentList from ProcessArtifactInstanceVersion v where v.id = ?1")
  List<Document> findAllDocuments(Long versionId);

  @Query(
      "select processArtifactInstanceVersion from ProcessArtifactInstanceVersion as processArtifactInstanceVersion where "
          +
          "?1 in elements(processArtifactInstanceVersion.documentList)")
  ProcessArtifactInstanceVersion findByDocument(Document document);

  List<ProcessArtifactInstanceVersion> findAll();
}
