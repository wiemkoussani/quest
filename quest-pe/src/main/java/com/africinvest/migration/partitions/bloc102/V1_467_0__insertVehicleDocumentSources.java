package com.africinvest.migration.partitions.bloc102;

import com.africinvest.erp.domain.document.DocumentSource;
import com.africinvest.erp.repository.document.DocumentSourceRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_467_0__insertVehicleDocumentSources extends BaseJavaMigration {

  public static final String INVESTORS = "INVESTOR";
  public static final String VEHICLE = "VEHICLE";
  private final DocumentSourceRepository documentSourceRepository = SpringUtility.getBean(DocumentSourceRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {

    List<DocumentSource> investorDocumentsSources = documentSourceRepository.findByModuleName(INVESTORS);
    List<String> existingVehicleDocumentsSources = documentSourceRepository.findByModuleName(VEHICLE).stream().map(DocumentSource::getSectionName).toList();
    List<DocumentSource> vehicleDocumentsSources = new ArrayList<>();
    investorDocumentsSources.forEach(investorDocumentSource -> {
      if( !existingVehicleDocumentsSources.contains(investorDocumentSource.getSectionName())){
        DocumentSource documentSource = new DocumentSource(VEHICLE, investorDocumentSource.getSectionName());
        vehicleDocumentsSources.add(documentSource);
      }
    });
    if (!vehicleDocumentsSources.isEmpty()) {
      documentSourceRepository.saveAll(vehicleDocumentsSources);
    }
  }
}
