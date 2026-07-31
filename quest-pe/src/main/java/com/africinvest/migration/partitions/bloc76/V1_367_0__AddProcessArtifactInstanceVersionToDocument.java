package com.africinvest.migration.partitions.bloc76;

import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.workflow.ProcessArtifactInstanceVersion;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.workflow.ProcessArtifactInstanceVersionRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_367_0__AddProcessArtifactInstanceVersionToDocument extends BaseJavaMigration {


  private final ProcessArtifactInstanceVersionRepository processArtifactInstanceVersionRepository = SpringUtility.getBean(
      ProcessArtifactInstanceVersionRepository.class);
  private final DocumentRepository documentRepository = SpringUtility.getBean(DocumentRepository.class);


  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    List<ProcessArtifactInstanceVersion> processArtifactInstanceVersions = processArtifactInstanceVersionRepository.findAll();
    processArtifactInstanceVersions.forEach(processArtifactInstanceVersion -> {
      List<Document> documents = processArtifactInstanceVersion.getDocumentList();
      documents.forEach(document -> {
        document.setProcessArtifactInstanceVersion(processArtifactInstanceVersion);
      });
      documentRepository.saveAll(documents);
    });
  }
}
