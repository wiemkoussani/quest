package com.africinvest.erp.service.monitoring;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * The outcome of deciding whether a detected change is worth running the full analysis
 * pipeline on, produced by {@link AnalysisDecisionService}.
 *
 * {@code verdict} is "ANALYZE" or "SKIP"; {@code reason} is the one-sentence audit-trail
 * justification logged for every deal this decision is made for.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record AnalysisDecision(String verdict, String reason) {

    /**
     * Fail-open by construction: only an explicit SKIP suppresses the pipeline. A missing,
     * blank, or unrecognised verdict runs it — a wrong skip costs more than a wasted run.
     */
    public boolean shouldAnalyze() {
        return verdict == null || !"SKIP".equalsIgnoreCase(verdict.strip());
    }

    public static AnalysisDecision analyze(String reason) {
        return new AnalysisDecision("ANALYZE", reason);
    }
}
