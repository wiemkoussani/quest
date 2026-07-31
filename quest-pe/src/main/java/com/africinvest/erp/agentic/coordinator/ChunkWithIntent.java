package com.africinvest.erp.agentic.coordinator;

public record ChunkWithIntent(
        String taskId,
        String toolResult,
        String subQuery,
        boolean needsChart,
        boolean needsDiagram
) {}