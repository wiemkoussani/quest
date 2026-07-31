package com.africinvest.erp.agentic.rag.retrieval;

import com.africinvest.erp.agentic.rag.config.RagProperties;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionTextParser;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * Retrieves a wide candidate set from pgvector, applies similarity threshold,
 * re-ranks lexically (no LLM), then limits chunks per document.
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "ai.rag.enabled", havingValue = "true")
public class RerankingDocumentRetriever implements DocumentRetriever {

    private final VectorStore ragVectorStore;
    private final RagProperties ragProperties;
    private final RagChunkReranker ragChunkReranker;

    public RerankingDocumentRetriever(
            @org.springframework.beans.factory.annotation.Qualifier("ragVectorStore") VectorStore ragVectorStore,
            RagProperties ragProperties,
            RagChunkReranker ragChunkReranker) {
        this.ragVectorStore = ragVectorStore;
        this.ragProperties = ragProperties;
        this.ragChunkReranker = ragChunkReranker;
    }

    @Override
    public List<Document> retrieve(Query query) {
        Filter.Expression filter = resolveFilter(query);
        int retrieveTopK = Math.max(ragProperties.getTopK(), ragProperties.getRetrieveTopK());

        SearchRequest.Builder requestBuilder = SearchRequest.builder()
                .query(query.text())
                .topK(retrieveTopK)
                .similarityThreshold(ragProperties.getSimilarityThreshold());

        if (filter != null) {
            requestBuilder.filterExpression(filter);
        }

        List<Document> candidates = ragVectorStore.similaritySearch(requestBuilder.build());
        if (candidates.isEmpty()) {
            log.debug("RAG retrieval: no chunks above similarity threshold {}", ragProperties.getSimilarityThreshold());
            return List.of();
        }

        List<Document> ranked = ragProperties.isLexicalRerankEnabled()
                ? ragChunkReranker.rerank(query.text(), candidates, ragProperties.getLexicalRerankWeight())
                : candidates;

        List<Document> limited = limitPerDocument(ranked, ragProperties.getTopK(), ragProperties.getMaxChunksPerDocument());

        log.debug(
                "RAG retrieval: candidates={}, afterRerank={}, returned={} (threshold={}, retrieveTopK={}, topK={})",
                candidates.size(),
                ranked.size(),
                limited.size(),
                ragProperties.getSimilarityThreshold(),
                retrieveTopK,
                ragProperties.getTopK()
        );
        return limited;
    }

    private List<Document> limitPerDocument(List<Document> ranked, int topK, int maxChunksPerDocument) {
        Map<String, Integer> perDocument = new LinkedHashMap<>();
        List<Document> result = new ArrayList<>();
        for (Document document : ranked) {
            if (result.size() >= topK) {
                break;
            }
            String documentId = String.valueOf(document.getMetadata().getOrDefault("documentId", "unknown"));
            int count = perDocument.getOrDefault(documentId, 0);
            if (count >= maxChunksPerDocument) {
                continue;
            }
            perDocument.put(documentId, count + 1);
            result.add(document);
        }
        return result;
    }

    private static Filter.Expression resolveFilter(Query query) {
        Object contextFilter = query.context().get(VectorStoreDocumentRetriever.FILTER_EXPRESSION);
        if (contextFilter instanceof Filter.Expression expression) {
            return expression;
        }
        if (contextFilter != null && StringUtils.hasText(contextFilter.toString())) {
            return new FilterExpressionTextParser().parse(contextFilter.toString());
        }
        return null;
    }
}
