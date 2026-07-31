package com.africinvest.erp.agentic.rag;

import com.africinvest.erp.agentic.rag.model.RagAnswerDTO;
import com.africinvest.erp.agentic.rag.retrieval.RerankingDocumentRetriever;
import com.africinvest.erp.repository.document.DocumentRepository;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@ConditionalOnProperty(name = "ai.rag.enabled", havingValue = "true")
public class RagQueryService implements IRagQueryService {

    private static final String RAG_SYSTEM_PROMPT = """
            You are a document assistant. Answer the user's question using ONLY the retrieved document context.

            Response style:
            - Be clear, factual, and well structured.
            - Use short paragraphs.
            - Use bullet points when listing multiple facts, dates, amounts, parties, or clauses.
            - If useful, use a short heading for the main topic.
            - Prefer concrete values from the documents over vague wording.
            - If the answer is not in the documents, say you could not find it.
            - Do not invent information.
            - Do not mention internal IDs, embeddings, chunk numbers, or technical metadata.

            End every response with exactly this block (raw JSON, no markdown):
            "suggestions": ["...", "...", "..."]
            Rules for suggestions:
            - Exactly 3 follow-up questions the user may ask next
            - Relevant to the documents and the answer you just gave
            - Specific and useful
            """;

    private final ChatClient ragChatClient;
    private final RerankingDocumentRetriever ragDocumentRetriever;
    private final IRagDocumentIndexService ragDocumentIndexService;
    private final DocumentRepository documentRepository;

    public RagQueryService(
            @Qualifier("ragChatClient") ChatClient ragChatClient,
            RerankingDocumentRetriever ragDocumentRetriever,
            IRagDocumentIndexService ragDocumentIndexService,
            DocumentRepository documentRepository) {
        this.ragChatClient = ragChatClient;
        this.ragDocumentRetriever = ragDocumentRetriever;
        this.ragDocumentIndexService = ragDocumentIndexService;
        this.documentRepository = documentRepository;
    }

    @Override
    public RagAnswerDTO answerQuestion(String question, List<Long> documentIds) {
        return answerQuestion(question, documentIds, List.of());
    }

    @Override
    public RagAnswerDTO answerQuestion(String question, List<Long> documentIds, List<String> documentNames) {
        if (question == null || question.isBlank()) {
            return new RagAnswerDTO("", List.of());
        }

        List<Long> scopedDocumentIds = resolveDocumentIds(documentIds, documentNames);
        if (scopedDocumentIds.isEmpty()) {
            return new RagAnswerDTO("No indexed documents are available for this search.", List.of());
        }

        ragDocumentIndexService.ensureIndexed(scopedDocumentIds);
        Filter.Expression filter = buildDocumentFilter(scopedDocumentIds);

        List<org.springframework.ai.document.Document> retrieved = retrieveDocuments(question, filter);
        if (retrieved.isEmpty()) {
            return new RagAnswerDTO(
                    "I could not find relevant information in the selected documents for this question.",
                    List.of()
            );
        }

        String answer = ragChatClient
                .prompt()
                .system(RAG_SYSTEM_PROMPT)
                .user(question)
                .advisors(advisor -> advisor.param(VectorStoreDocumentRetriever.FILTER_EXPRESSION, filter))
                .call()
                .content();

        List<String> sourceNames = extractSourceNames(retrieved, scopedDocumentIds);
        return new RagAnswerDTO(answer == null ? "" : answer.trim(), sourceNames);
    }

    private List<Long> resolveDocumentIds(List<Long> documentIds, List<String> documentNames) {
        if (documentNames != null && !documentNames.isEmpty()) {
            List<com.africinvest.erp.domain.document.Document> indexed = documentRepository.findAllIndexedForSearch();
            List<String> normalizedNames = documentNames.stream()
                    .filter(Objects::nonNull)
                    .map(name -> name.trim().toLowerCase(Locale.ROOT))
                    .filter(name -> !name.isBlank())
                    .toList();

            List<Long> matched = indexed.stream()
                    .filter(doc -> matchesAnyName(doc.getName(), normalizedNames))
                    .map(com.africinvest.erp.domain.document.Document::getId)
                    .toList();

            if (!matched.isEmpty()) {
                return matched;
            }
        }

        if (documentIds == null || documentIds.isEmpty()) {
            return documentRepository.findAllIndexedForSearch().stream()
                    .map(com.africinvest.erp.domain.document.Document::getId)
                    .toList();
        }
        return documentIds;
    }

    private boolean matchesAnyName(String documentName, List<String> normalizedNames) {
        if (documentName == null) {
            return false;
        }
        String normalizedDocName = documentName.trim().toLowerCase(Locale.ROOT);
        return normalizedNames.stream().anyMatch(name ->
                normalizedDocName.contains(name) || name.contains(normalizedDocName)
        );
    }

    private Filter.Expression buildDocumentFilter(List<Long> documentIds) {
        FilterExpressionBuilder builder = new FilterExpressionBuilder();
        if (documentIds.size() == 1) {
            return builder.eq("documentId", String.valueOf(documentIds.get(0))).build();
        }

        FilterExpressionBuilder.Op expression = null;
        for (Long documentId : documentIds) {
            FilterExpressionBuilder.Op current = builder.eq("documentId", String.valueOf(documentId));
            expression = expression == null ? current : builder.or(expression, current);
        }
        return expression.build();
    }

    private List<org.springframework.ai.document.Document> retrieveDocuments(String question, Filter.Expression filter) {
        Query query = Query.builder()
                .text(question)
                .context(Map.of(VectorStoreDocumentRetriever.FILTER_EXPRESSION, filter))
                .build();

        return ragDocumentRetriever.retrieve(query);
    }

    private List<String> extractSourceNames(
            List<org.springframework.ai.document.Document> retrieved,
            List<Long> scopedDocumentIds) {
        Set<String> names = new LinkedHashSet<>();
        for (org.springframework.ai.document.Document document : retrieved) {
            Object name = document.getMetadata().get("documentName");
            if (name != null && !name.toString().isBlank()) {
                names.add(name.toString());
            }
        }

        if (!names.isEmpty()) {
            return new ArrayList<>(names);
        }

        if (scopedDocumentIds.size() == 1) {
            return documentRepository.findById(scopedDocumentIds.get(0))
                    .map(com.africinvest.erp.domain.document.Document::getName)
                    .map(List::of)
                    .orElse(List.of());
        }
        return List.of();
    }
}
