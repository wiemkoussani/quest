package com.africinvest.erp.agentic.coordinator;
import java.util.List;

public record AgentTask(
        String taskId,
        String agentName,
        String subQuery,
        List<String> dependsOn,
        boolean needsChart,
        boolean needsDiagram
) {}
