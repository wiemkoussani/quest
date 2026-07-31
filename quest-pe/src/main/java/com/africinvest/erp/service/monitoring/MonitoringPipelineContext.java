package com.africinvest.erp.service.monitoring;

import com.africinvest.erp.agentic.model.news.ArticleResultDTO;

import java.util.ArrayList;
import java.util.List;

/**
 * Per-run state for one {@code runPipeline} invocation, threaded through the
 * ReAct orchestrator's tool calls instead of being passed back and forth as
 * LLM-generated tool arguments. One instance per run — never a shared bean.
 */
class MonitoringPipelineContext {

    final String companyName;
    final List<ArticleResultDTO> articles;
    final String financialContext;
    final List<SnapshotChange> snapshotChanges;
    final List<String> warnings = new ArrayList<>();

    List<ArticleSignal> signals;
    AnalysisWithAlerts analysis;
    AnalysisWithAlerts finalAnalysis;
    boolean extractionDegraded;

    /** Bounds the agent's autonomy: extraction may run once, then at most one corrective re-run. */
    int extractionRuns;

    MonitoringPipelineContext(String companyName, List<ArticleResultDTO> articles,
                              String financialContext, List<SnapshotChange> snapshotChanges) {
        this.companyName = companyName;
        this.articles = articles;
        this.financialContext = financialContext;
        this.snapshotChanges = snapshotChanges;
    }
}
