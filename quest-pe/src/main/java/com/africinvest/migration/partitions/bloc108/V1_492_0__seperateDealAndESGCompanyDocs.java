package com.africinvest.migration.partitions.bloc108;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.document.DocumentSource;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.document.DocumentSourceRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_492_0__seperateDealAndESGCompanyDocs extends BaseJavaMigration {

  private final DocumentRepository documentRepository = SpringUtility.getBean(DocumentRepository.class);
  private final DocumentSourceRepository documentSourceRepository = SpringUtility.getBean(DocumentSourceRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<Document> esgDocuments = documentRepository.findAllByEsgCompanyIsNotNull();
    DocumentSource documentSource = documentSourceRepository.findDocumentSourceByModuleNameAndSectionName("DEAL", "ESG.DOCUMENTS");
    if (!esgDocuments.isEmpty()) {
      List<Document> newClones = new ArrayList<>();

      for (Document refDoc : esgDocuments) {
        List<Deal> deals = refDoc.getEsgCompany().getDeals();
        if (deals == null || deals.isEmpty()) {
          continue;
        }
        boolean first = true;
        for (Deal deal : deals) {
          if (first) {
            refDoc.setDeal(deal);
            refDoc.setDocumentSource(documentSource);
            first = false;
          } else {
            Document newDoc = refDoc.clone();
            newDoc.setDeal(deal);
            newDoc.setDocumentSource(documentSource);
            newClones.add(newDoc);
          }
        }
      }
      documentRepository.saveAll(newClones);
    }
  }
}
