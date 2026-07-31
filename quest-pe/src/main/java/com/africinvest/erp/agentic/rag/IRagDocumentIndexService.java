package com.africinvest.erp.agentic.rag;

import com.africinvest.erp.agentic.rag.model.RagAnswerDTO;
import com.africinvest.erp.domain.document.Document;
import java.util.List;

public interface IRagDocumentIndexService {

    String indexDocument(Document document);

    void indexDocumentById(Long documentId);

    void indexAllPublicDocuments();

    void deleteDocumentIndex(Long documentId);

    boolean isIndexed(Long documentId);

    List<String> ensureIndexed(List<Long> documentIds);
}
