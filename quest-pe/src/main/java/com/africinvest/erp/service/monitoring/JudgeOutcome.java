package com.africinvest.erp.service.monitoring;

import java.util.List;

/** Judge verdict plus the corrected result — lets the orchestrator tool see quality/issues instead of discarding them after logging. */
record JudgeOutcome(AnalysisWithAlerts result, String quality, List<String> issues) {}
