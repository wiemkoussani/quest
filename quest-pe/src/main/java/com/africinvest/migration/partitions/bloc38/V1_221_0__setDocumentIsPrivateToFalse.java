package com.africinvest.migration.partitions.bloc38;

import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.migration.SpringUtility;
import java.util.Collection;
import java.util.HashSet;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_221_0__setDocumentIsPrivateToFalse extends BaseJavaMigration {


  private final DocumentRepository documentRepository = SpringUtility.getBean(
      DocumentRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    Collection<Document> documents = new HashSet<>();
    documentRepository.findAll().forEach(
        document -> {
          if (document.getIsPrivate() == null) {
            document.setIsPrivate(false);
            documents.add(document);
          }
        }
    );
    documentRepository.saveAll(documents);

  }
}
