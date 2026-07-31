package com.africinvest.erp.agentic.rag.retrieval;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * Lexical re-ranking over vector candidates. No LLM call — token overlap only.
 */
@Component
public class RagChunkReranker {

    private static final Set<String> STOP_WORDS = Set.of(
            "a", "an", "the", "and", "or", "of", "in", "on", "at", "to", "for", "from", "with",
            "is", "are", "was", "were", "be", "been", "what", "which", "who", "how", "when",
            "where", "why", "does", "do", "did", "can", "could", "would", "should", "about",
            "this", "that", "these", "those", "me", "my", "our", "your", "their", "its",
            "search", "find", "show", "list", "tell", "give", "documents", "document", "file"
    );

    public List<Document> rerank(String question, List<Document> candidates, double lexicalWeight) {
        if (candidates == null || candidates.isEmpty() || !StringUtils.hasText(question)) {
            return candidates == null ? List.of() : candidates;
        }

        double weight = Math.max(0.0, Math.min(1.0, lexicalWeight));
        Set<String> queryTokens = tokenize(question);
        if (queryTokens.isEmpty()) {
            return candidates;
        }

        List<ScoredDocument> scored = new ArrayList<>(candidates.size());
        for (Document candidate : candidates) {
            double vectorScore = candidate.getScore() != null ? candidate.getScore() : 0.0;
            double lexicalScore = lexicalOverlap(queryTokens, tokenize(candidate.getText()));
            double combined = ((1.0 - weight) * vectorScore) + (weight * lexicalScore);
            scored.add(new ScoredDocument(candidate, combined));
        }

        scored.sort(Comparator.comparingDouble(ScoredDocument::combinedScore).reversed());
        return scored.stream().map(ScoredDocument::document).toList();
    }

    private static double lexicalOverlap(Set<String> queryTokens, Set<String> chunkTokens) {
        if (queryTokens.isEmpty() || chunkTokens.isEmpty()) {
            return 0.0;
        }
        int matches = 0;
        for (String token : queryTokens) {
            if (chunkTokens.contains(token)) {
                matches++;
            }
        }
        return (double) matches / queryTokens.size();
    }

    private static Set<String> tokenize(String text) {
        Set<String> tokens = new HashSet<>();
        if (!StringUtils.hasText(text)) {
            return tokens;
        }
        for (String raw : text.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}]+")) {
            if (raw.length() < 2 || STOP_WORDS.contains(raw)) {
                continue;
            }
            tokens.add(raw);
        }
        return tokens;
    }

    private record ScoredDocument(Document document, double combinedScore) {}
}
