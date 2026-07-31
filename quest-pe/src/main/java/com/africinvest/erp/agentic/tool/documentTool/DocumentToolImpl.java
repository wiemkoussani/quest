package com.africinvest.erp.agentic.tool.documentTool;

import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.agentic.model.document.DocumentContentResponseDTO;
import com.africinvest.erp.agentic.rag.IRagQueryService;
import com.africinvest.erp.agentic.rag.model.RagAnswerDTO;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnProperty(name = "ai.rag.enabled", havingValue = "true")
public class DocumentToolImpl implements IDocumentTool {

    private final IRagQueryService ragQueryService;

    public DocumentToolImpl(IRagQueryService ragQueryService) {
        this.ragQueryService = ragQueryService;
    }

    @Override
    public ExplainableModelResponse<DocumentContentResponseDTO> searchDocumentContent(
            String question,
            List<String> documentNames) {
        log.info("[MODEL TOOL] searchDocumentContent question='{}', documentNames={}", question, documentNames);
        ExplainableModelResponse<DocumentContentResponseDTO> response = new ExplainableModelResponse<>();

        if (question == null || question.isBlank()) {
            return response.error("A question is required to search document content.", "Ask the user to clarify their question.");
        }

        try {
            RagAnswerDTO ragAnswer = ragQueryService.answerQuestion(question, List.of(), documentNames);
            if (ragAnswer.answer() == null || ragAnswer.answer().isBlank()) {
                return response.noResults(
                        "No relevant information found in the searched documents.",
                        "Try rephrasing the question or specifying a document name."
                );
            }

            DocumentContentResponseDTO content = new DocumentContentResponseDTO(
                    ragAnswer.answer(),
                    ragAnswer.sourceDocumentNames()
            );
            return response.success(content, "Answer retrieved from internal document search.");
        } catch (Exception e) {
            log.error("[MODEL TOOL] searchDocumentContent failed: {}", e.getMessage(), e);
            return response.error(
                    "Failed to search document content.",
                    "Inform the user that document search is temporarily unavailable."
            );
        }
    }
}
