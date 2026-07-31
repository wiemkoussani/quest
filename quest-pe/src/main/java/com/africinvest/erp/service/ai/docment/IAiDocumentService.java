package com.africinvest.erp.service.ai.docment;

import com.africinvest.erp.domain.document.Document;
import org.springframework.scheduling.annotation.Async;

import java.util.List;

public interface IAiDocumentService {

    /**
     * Asynchronously uploads all eligible documents into QuestAI.
     * <p>
     * Documents are validated, uploaded in batches, and their references
     * are updated accordingly.
     */
    @Async
    void uploadAllDocumentsIntoQuestAi();

    void uploadSingleDocumentIntoQuestAi(Long id);


    List<String> validateAndUploadIntoQuestAi(List<Long> documentIds);

    String uploadDocumentIntoQuestAi(Long documentId);
}
