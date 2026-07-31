package com.africinvest.erp.service.monitoring;

import com.africinvest.erp.agentic.model.news.ArticleResultDTO;
import com.fasterxml.jackson.core.json.JsonReadFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import dev.langchain4j.service.AiServices;
import lombok.extern.slf4j.Slf4j;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Layer 2 of the nightly sweep's two-layer gate. Layer 1 (the deterministic delta check in
 * {@link ProactiveMonitoringAgent}) answers "did anything change?" for free; this answers
 * "is that change worth the pipeline?" with a single classification call over the new
 * headlines/summaries and portfolio changes.
 *
 * <p>Called directly by the sweep, before {@link MonitoringAgentService#run}. This only DECIDES
 * whether to proceed; it never acquires data the pipeline itself would need. On-demand analyst
 * reports bypass it entirely.
 *
 * <p>Fails open: any error, empty response, or unparseable output yields ANALYZE.
 */
@Slf4j
public class AnalysisDecisionService {

    // Same tolerance as MonitoringAnalysisService — NIM output occasionally embeds a literal
    // newline inside a JSON string value rather than escaping it.
    private final ObjectMapper objectMapper = JsonMapper.builder()
            .enable(JsonReadFeature.ALLOW_UNESCAPED_CONTROL_CHARS)
            .build();

    private final NimModelFactory nimModelFactory;
    /** Non-null only under the test constructor below — bypasses real client construction. */
    private final MonitoringAiServices.AnalysisDecider testDecider;

    public AnalysisDecisionService(NimModelFactory nimModelFactory) {
        this.nimModelFactory = nimModelFactory;
        this.testDecider = null;
    }

    /** Test seam — lets {@link #classify}'s response-parsing and fail-open logic be exercised
     *  against a mocked decider, without touching NIM. */
    AnalysisDecisionService(MonitoringAiServices.AnalysisDecider testDecider) {
        this.nimModelFactory = null;
        this.testDecider = testDecider;
    }

    /**
     * Decides whether a detected delta warrants the full pipeline.
     * Never throws — callers can treat the result as authoritative.
     *
     * @param dealName fund-suffixed deal identifier, used for logging/labeling
     */
    public AnalysisDecision classify(String dealName, String companyName,
                                     List<ArticleResultDTO> newArticles, List<SnapshotChange> snapshotChanges) {
        try {
            MonitoringAiServices.AnalysisDecider decider = testDecider != null ? testDecider : buildDecider();

            String raw = decider.decide(buildDecisionPrompt(dealName, newArticles, snapshotChanges));

            return parseVerdict(dealName, raw);

        } catch (Exception e) {
            log.warn("[AnalysisDecision] deal={} — decision check FAILED ({}); failing open to ANALYZE",
                    dealName, e.getMessage(), e);
            return AnalysisDecision.analyze("Decision check failed (" + e.getMessage() + ") — failed open.");
        }
    }

    private MonitoringAiServices.AnalysisDecider buildDecider() {
        return AiServices
                .builder(MonitoringAiServices.AnalysisDecider.class)
                .chatModel(nimModelFactory.extractionModel())
                .build();
    }

    private String buildDecisionPrompt(String dealName, List<ArticleResultDTO> newArticles,
                                       List<SnapshotChange> snapshotChanges) {
        StringBuilder sb = new StringBuilder();
        sb.append("Deal: ").append(dealName).append("\n\n");

        sb.append("NEW ARTICLES SINCE LAST RUN:\n");
        if (newArticles.isEmpty()) {
            sb.append("(none)\n");
        } else {
            for (int i = 0; i < newArticles.size(); i++) {
                ArticleResultDTO a = newArticles.get(i);
                sb.append(i + 1).append(". ").append(safe(a.getTitle()))
                        .append(" — ").append(safe(a.getSource()))
                        .append(", ").append(a.getPublishedAt() != null
                                ? a.getPublishedAt().format(DateTimeFormatter.ISO_LOCAL_DATE) : "unknown date")
                        .append("\n   ").append(safe(a.getSummary())).append("\n");
            }
        }

        sb.append("\nPORTFOLIO DATA CHANGES SINCE LAST BASELINE:\n");
        if (snapshotChanges.isEmpty()) {
            sb.append("(none)\n");
        } else {
            for (SnapshotChange c : snapshotChanges) {
                sb.append(c.formatted()).append("\n");
            }
        }

        return sb.toString();
    }

    private String safe(String v) { return v != null ? v : ""; }

    private AnalysisDecision parseVerdict(String dealName, String raw) {
        if (raw == null || raw.isBlank()) {
            log.warn("[AnalysisDecision] deal={} — empty response; failing open to ANALYZE", dealName);
            return AnalysisDecision.analyze("Empty response — failed open.");
        }

        try {
            AnalysisDecision decision = objectMapper.readValue(extractJson(raw), AnalysisDecision.class);
            if (decision == null || decision.verdict() == null || decision.verdict().isBlank()) {
                log.warn("[AnalysisDecision] deal={} — no verdict field in response \"{}\"; failing open to ANALYZE",
                        dealName, truncate(raw, 200));
                return AnalysisDecision.analyze("Response carried no verdict — failed open.");
            }
            return decision;
        } catch (Exception e) {
            log.warn("[AnalysisDecision] deal={} — unparseable response \"{}\" ({}); failing open to ANALYZE",
                    dealName, truncate(raw, 200), e.getMessage());
            return AnalysisDecision.analyze("Response was unparseable — failed open.");
        }
    }

    /** Strips code fences and any prose the model wrapped around the JSON object. */
    private String extractJson(String raw) {
        String cleaned = raw.strip();
        if (cleaned.startsWith("```")) {
            cleaned = cleaned.replaceAll("^```(?:json)?\\s*", "").replaceAll("```\\s*$", "").strip();
        }
        if (cleaned.startsWith("{")) return cleaned;
        int start = cleaned.indexOf('{');
        int end   = cleaned.lastIndexOf('}');
        return (start >= 0 && end > start) ? cleaned.substring(start, end + 1) : cleaned;
    }

    private String truncate(String v, int max) {
        return v.length() > max ? v.substring(0, max) + "…" : v;
    }
}
