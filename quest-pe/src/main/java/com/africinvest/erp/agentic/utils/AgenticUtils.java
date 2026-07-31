package com.africinvest.erp.agentic.utils;

import jakarta.annotation.Nullable;
import org.apache.commons.text.similarity.JaroWinklerSimilarity;
import org.apache.commons.text.similarity.LevenshteinDistance;

import javax.validation.constraints.NotNull;
import java.util.AbstractMap;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Utility class for agentic processing helpers.
 */
public class AgenticUtils {

    private AgenticUtils() {}
    private static final int MAX_DISTANCE_THRESHOLD = 2;
    public static final LevenshteinDistance levenshtein = new LevenshteinDistance(MAX_DISTANCE_THRESHOLD);

    private static final JaroWinklerSimilarity jaroWinkler = new JaroWinklerSimilarity();
    private static final double SIMILARITY_THRESHOLD = 0.8;

    /**
     * Returns the closest match from candidates within the threshold, or empty if none found.
     */
    public static Optional<String> findClosestMatch(String input, List<String> candidates, Integer threshold) {
        if (input == null || candidates == null || candidates.isEmpty()) return Optional.empty();

        String normalizedInput = input.toLowerCase().trim();
        LevenshteinDistance appliedLevenshtein = threshold != null ? new LevenshteinDistance(threshold) : levenshtein;

        return candidates.stream()
                .map(candidate -> new AbstractMap.SimpleEntry<>(candidate, appliedLevenshtein.apply(normalizedInput, candidate.toLowerCase().trim())))
                .filter(entry -> entry.getValue() != -1)  // exclude beyond threshold first
                .min(Comparator.comparingInt(AbstractMap.SimpleEntry::getValue))
                .map(AbstractMap.SimpleEntry::getKey);
    }

    /**
     * Resolves a list of input strings to their closest matches from candidates.
     * Unmatched inputs are skipped.
     */
    public static List<String> resolveMatchesWithLevenshtein(List<String> inputs, List<String> candidates) {
        if (inputs == null || inputs.isEmpty()) return List.of();
        return inputs.stream()
                .map(input -> findClosestMatch(input, candidates, computeThreshold(input)))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .distinct()  // avoid duplicate matches
                .toList();
    }

    /**
     * Dynamic threshold based on input length:
     * - short  (1-3 chars)  → 1  e.g. "IC", "COD"
     * - medium (4-6 chars)  → 2  e.g. "IPAE3", "Virtual"
     * - long   (7+ chars)   → 3  e.g. "Healthcare", "DDD Healthcare"
     */
    private static int computeThreshold(String input) {
        int length = input.length();
        if (length <= 3) return 2;
        if (length <= 6) return 3;
        return 4;
    }

    public static List<String> resolveMatchesWithSimilaritySearch(@NotNull List<String> inputs, @NotNull List<String> candidates, @Nullable Double similarityThreshold) {
        if (inputs == null || inputs.isEmpty()) return List.of();
        Double threshold = similarityThreshold== null ? SIMILARITY_THRESHOLD :similarityThreshold;
        return inputs.stream()
                .flatMap(input -> {
                    if (input == null || input.isBlank()) return Stream.empty();

                    String normalizedInput = input.toLowerCase().trim();

                    // stage 1 — contains: handles partial names like "Biophonia" → ["Biophonia_Alzà", "Biophonia_IPAE"]
                    List<String> containsMatches = candidates.stream()
                            .filter(c -> c.toLowerCase().trim().contains(normalizedInput))
                            .toList();

                    if (!containsMatches.isEmpty()) return containsMatches.stream();


                    // similarity match — returns ALL candidates above threshold
                    List<AbstractMap.SimpleEntry<String, Double>> similarityMatches = candidates.stream()
                            .map(c -> new AbstractMap.SimpleEntry<>(c, jaroWinkler.apply(normalizedInput, c.toLowerCase().trim())))
                            .filter(e -> e.getValue() >= threshold)
                            .sorted(Comparator.comparingDouble(AbstractMap.SimpleEntry<String, Double>::getValue).reversed())
                            .toList();

                    if (!similarityMatches.isEmpty()) return similarityMatches.stream().map(AbstractMap.SimpleEntry::getKey);

                    // fallback to levenshtein for short codes ("IC", "COD")
                    return findClosestMatch(input, candidates,null).stream();
                })
                .distinct()
                .toList();
    }
}
