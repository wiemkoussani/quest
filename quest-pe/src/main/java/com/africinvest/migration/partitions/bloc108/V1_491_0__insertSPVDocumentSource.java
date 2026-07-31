package com.africinvest.migration.partitions.bloc108;

import com.africinvest.erp.domain.document.DocumentSource;
import com.africinvest.erp.repository.document.DocumentSourceRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_491_0__insertSPVDocumentSource extends BaseJavaMigration {

  public static final String SPV = "SPV";
  private final DocumentSourceRepository documentSourceRepository = SpringUtility.getBean(DocumentSourceRepository.class);
  List<String> spvDocsSections = List.of("SPV.SPV_ITEMS.SPV_DOCUMENTS");

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {

    List<DocumentSource> spvDocumentsSources = documentSourceRepository.findByModuleName(SPV);
    List<String> existingSPVDocumentsSources = spvDocumentsSources.stream().map(DocumentSource::getSectionName)
        .toList();
    List<DocumentSource> newSPVDocumentsSources = new ArrayList<>();
    spvDocsSections.forEach(docSource -> {
      if (!existingSPVDocumentsSources.contains(docSource)) {
        DocumentSource documentSource = new DocumentSource(SPV, docSource);
        newSPVDocumentsSources.add(documentSource);
      }
    });
    if (!newSPVDocumentsSources.isEmpty()) {
      documentSourceRepository.saveAll(newSPVDocumentsSources);
    }
  }
}
