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

public class V1_493_0__seperateDealAndCompanyDocs extends BaseJavaMigration {

  private final DocumentRepository documentRepository = SpringUtility.getBean(DocumentRepository.class);
  private final DocumentSourceRepository documentSourceRepository = SpringUtility.getBean(DocumentSourceRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<Document> documents = documentRepository.findAllByCompanyIsNotNullAndDealIsNull();
    DocumentSource documentSourceDeal = documentSourceRepository.findDocumentSourceByModuleNameAndSectionName("DEAL",
        "DEAL.DEAL_ITEMS.DOCUMENTS");
    DocumentSource documentSourceCompany = documentSourceRepository.findDocumentSourceByModuleNameAndSectionName("COMPANY",
        "COMPANY.DOCUMENTS");
    if (!documents.isEmpty()) {
      List<Document> newClones = new ArrayList<>();

      for (Document refDoc : documents) {
        List<Deal> deals = refDoc.getCompany().getDeals();
        if (deals == null || deals.isEmpty()) {
          continue;
        }
        boolean first = true;
        for (Deal deal : deals) {
          if (first) {
            refDoc.setDeal(deal);
            refDoc.setDocumentSource(documentSourceDeal);

            Document twin = refDoc.clone();
            twin.setDeal(deal);
            twin.setDocumentSource(documentSourceCompany);
            newClones.add(twin);

            first = false;
          } else {
            Document newDoc = refDoc.clone();
            newDoc.setDeal(deal);
            newDoc.setDocumentSource(documentSourceDeal);
            newClones.add(newDoc);
          }
        }
      }
      documentRepository.saveAll(documents);
      documentRepository.saveAll(newClones);
    }
  }
}
