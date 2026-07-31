package com.africinvest.erp.service.monitoring;

import dev.langchain4j.agent.tool.Tool;
import lombok.extern.slf4j.Slf4j;

/**
 * Wraps the three monitoring pipeline stages as LangChain4j tools for the
 * ReAct orchestrator. Instantiated fresh per pipeline run (not a Spring bean)
 * since it carries mutable {@link MonitoringPipelineContext} state.
 *
 * Each method guards on the previous stage's output being present instead of
 * trusting the orchestrator model to call tools in order — an out-of-order
 * call gets a plain-text instruction back, which the model self-corrects on,
 * rather than silently running on stale/missing data.
 */
@Slf4j
class MonitoringPipelineTools {

    private final MonitoringAnalysisService owner;
    private final MonitoringPipelineContext context;

    MonitoringPipelineTools(MonitoringAnalysisService owner, MonitoringPipelineContext context) {
        this.owner = owner;
        this.context = context;
    }

    private static final int MAX_EXTRACTION_RUNS = 2;

    @Tool("Extracts structured signals (entity, event type, PE relevance) from the company's news articles. " +
            "Always call this first, before analyzeCompany or judgeAnalysis.")
    String extractSignals() {
        if (context.extractionRuns >= MAX_EXTRACTION_RUNS) {
            return "ERROR: extraction already re-run once — proceed with the current signals instead of calling this again.";
        }
        context.extractionRuns++;
        context.signals = owner.batchExtractSignals(context.articles, context.warnings);
        context.extractionDegraded = !context.warnings.isEmpty();
        // Re-extraction invalidates any downstream results computed from the old signal set.
        context.analysis = null;
        context.finalAnalysis = null;

        int riskCount = (int) context.signals.stream().filter(s -> "risk".equals(s.peRelevance())).count();
        String result = "Extracted " + context.signals.size() + " signal(s) from " + context.articles.size()
                + " article(s), " + riskCount + " flagged risk-relevant.";
        log.info("[Monitoring] Tool call — extractSignals -> {}", result);
        return result;
    }

    @Tool("Runs the unified strategic/risk analysis over the previously extracted signals and financial context, " +
            "producing a SWOT-style analysis and alert candidates. Requires extractSignals to have been called first.")
    String analyzeCompany() {
        if (context.signals == null) {
            return "ERROR: no signals available. Call extractSignals first.";
        }
        if (context.signals.isEmpty() && !context.articles.isEmpty() && context.extractionRuns < MAX_EXTRACTION_RUNS) {
            return "ERROR: extraction produced 0 signal(s) from " + context.articles.size()
                    + " article(s). Call extractSignals again to retry once, then proceed with analyzeCompany "
                    + "even if it still returns 0.";
        }
        context.analysis = owner.unifiedAnalysis(
                context.companyName, context.signals, context.financialContext, context.snapshotChanges);
        context.finalAnalysis = null;

        if (context.analysis == null) {
            return "Analysis could not be generated from the current signals.";
        }
        String result = "Generated analysis from " + context.signals.size() + " signal(s) — risk="
                + context.analysis.analysis().getRiskLevel() + ", " + context.analysis.alerts().size()
                + " alert(s).";
        log.info("[Monitoring] Tool call — analyzeCompany -> {}", result);
        return result;
    }

    @Tool("Runs a judge pass that reviews the analysis and alerts for quality issues and applies corrections. " +
            "Requires analyzeCompany to have produced a result first. Call this last.")
    String judgeAnalysis() {
        if (context.analysis == null) {
            return "ERROR: no analysis available. Call analyzeCompany first (and ensure it produced a result).";
        }
        JudgeOutcome outcome = owner.judgePass(
                context.companyName, context.analysis, context.signals, context.articles,
                context.financialContext);
        context.finalAnalysis = outcome.result();

        String issuesText = (outcome.issues() == null || outcome.issues().isEmpty())
                ? "none" : String.join("; ", outcome.issues());
        String result = "Judge pass complete — quality=" + outcome.quality() + ", risk="
                + context.finalAnalysis.analysis().getRiskLevel() + ", "
                + context.finalAnalysis.alerts().size() + " alert(s) after corrections. Issues: " + issuesText;
        log.info("[Monitoring] Tool call — judgeAnalysis -> {}", result);
        return result;
    }
}
