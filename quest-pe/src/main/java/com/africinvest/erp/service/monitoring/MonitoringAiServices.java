package com.africinvest.erp.service.monitoring;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public final class MonitoringAiServices {

    private MonitoringAiServices() {}

    public interface SignalExtractor {
        @SystemMessage(MonitoringPrompts.BATCH_EXTRACTION_SYSTEM_PROMPT)
        String extractSignals(@UserMessage String articlesPrompt);
    }

    public interface AnalysisService {
        @SystemMessage(MonitoringPrompts.UNIFIED_ANALYSIS_SYSTEM_PROMPT)
        String analyze(@UserMessage String analysisPrompt);
    }

    public interface JudgeService {
        @SystemMessage(MonitoringPrompts.JUDGE_SYSTEM_PROMPT)
        String judge(@UserMessage String judgePrompt);
    }

    /** Drives the extract → analyze → judge pipeline as tool calls instead of a fixed Java sequence. */
    public interface PipelineOrchestrator {
        @SystemMessage(MonitoringPrompts.MONITORING_PIPELINE_AGENT_PROMPT)
        String run(@UserMessage String instruction);
    }

    /**
     * Sweep-layer check: decides whether a detected delta is worth running the pipeline on, in
     * a single classification call. Built and called directly by AnalysisDecisionService — a
     * separate AiServices client from {@link PipelineOrchestrator}, entirely uninvolved with it.
     */
    public interface AnalysisDecider {
        @SystemMessage(MonitoringPrompts.ANALYSIS_DECISION_SYSTEM_PROMPT)
        String decide(@UserMessage String instruction);
    }
}
