package com.africinvest.migration.partitions.bloc89;

import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.repository.document.DocumentCleanUpRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.migration.SpringUtility;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_416_0__UpdateDocumentsFileDataFromFolder extends BaseJavaMigration {

  private final DocumentCleanUpRepository documentCleanUpRepository = SpringUtility.getBean(DocumentCleanUpRepository.class);
  private final DocumentRepository documentRepository = SpringUtility.getBean(DocumentRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    long MAX_SIZE_MB = 51 * 1024 * 1024;
    List<Document> documents = documentCleanUpRepository.findEmptyDataPathReferencedDocuments();

    for (Document document : documents) {
      File file = new File(document.getPath());

      if (!file.exists()) {
        System.out.println("File not found: " + file.getAbsolutePath());
      } else if (!file.isFile()) {
        System.out.println("Path is not a valid file: " + file.getAbsolutePath());
      } else if (file.length() > MAX_SIZE_MB) {
        System.out.println("File size exceeds 50MB: " + file.getAbsolutePath());
      } else {
        try {
          byte[] fileData = Files.readAllBytes(file.toPath());
          document.setData(fileData);
          documentRepository.save(document);
        } catch (IOException e) {
          System.out.println("Error reading file: " + file.getAbsolutePath() + " - " + e.getMessage());
        }
      }
    }
  }
}
