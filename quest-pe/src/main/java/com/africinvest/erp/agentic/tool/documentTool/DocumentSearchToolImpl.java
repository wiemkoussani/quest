package com.africinvest.erp.agentic.tool.documentTool;

import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.agentic.model.document.DocumentModelDTO;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.repository.document.DocumentRepository;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@ConditionalOnProperty(name = "ai.rag.enabled", havingValue = "true")
public class DocumentSearchToolImpl implements IDocumentSearchTool {

    private final DocumentRepository documentRepository;
    private final DocumentMapper documentMapper;

    public DocumentSearchToolImpl(DocumentRepository documentRepository, DocumentMapper documentMapper) {
        this.documentRepository = documentRepository;
        this.documentMapper = documentMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public ExplainableModelResponse<List<DocumentModelDTO>> searchDocumentsByName(String name) {
        log.info("[MODEL TOOL] searchDocumentsByName called with name: '{}'", name);
        ExplainableModelResponse<List<DocumentModelDTO>> response = new ExplainableModelResponse<>();

        List<Document> documents;
        if (name == null || name.isBlank()) {
            documents = documentRepository.findAllIndexedForSearch();
        } else {
            documents = documentRepository.findIndexedByNameContaining(name.trim());
        }

        if (documents.isEmpty()) {
            return response.noResults(
                    "No indexed documents found" + (name != null && !name.isBlank() ? " matching '" + name + "'." : "."),
                    "Try a different keyword or ask a content question."
            );
        }

        return response.success(
                documentMapper.documentListToDocumentModelDtoList(documents),
                "Found " + documents.size() + " document(s)."
        );
    }
}
