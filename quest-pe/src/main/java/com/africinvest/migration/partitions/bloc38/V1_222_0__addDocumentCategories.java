package com.africinvest.migration.partitions.bloc38;

import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_222_0__addDocumentCategories extends BaseJavaMigration {


  private final DocumentRepository documentRepository = SpringUtility.getBean(
      DocumentRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    documentRepository.findAll().forEach(document -> {
          if (document.getCategory() != null && document.getCategories().isEmpty()) {
            document.getCategories().add(document.getCategory());
            documentRepository.save(document);
          }
        }
    );
  }
}
