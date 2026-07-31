package com.africinvest.migration.partitions.bloc113;

import com.africinvest.erp.domain.document.DocumentSource;
import com.africinvest.erp.repository.document.DocumentSourceRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_514_0__insertCommitteeModuleDocumentSources extends BaseJavaMigration {

  public static final String COMMITTEE = "COMMITTEE";
  public static final List<String> COMMITEE_SECTIONS = Arrays.asList("COMMITTEE.DETAILS", "COMMITTEE.FOLLOW_UP");
  private final DocumentSourceRepository documentSourceRepository = SpringUtility.getBean(DocumentSourceRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {

    List<DocumentSource> existingCommitteDocSource = documentSourceRepository.findByModuleName(COMMITTEE);
    if (existingCommitteDocSource != null && !existingCommitteDocSource.isEmpty()) {
      return;
    }
    List<DocumentSource> newCommitteeDocSources = new ArrayList<>();

    for (String sectionName : COMMITEE_SECTIONS) {
      DocumentSource documentSource = new DocumentSource(COMMITTEE, sectionName);
      newCommitteeDocSources.add(documentSource);
    }
    if (!newCommitteeDocSources.isEmpty()) {
      documentSourceRepository.saveAll(newCommitteeDocSources);
    }
  }
}
