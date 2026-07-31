package com.africinvest.erp.agentic.coordinator;

import com.africinvest.erp.agentic.model.routing.QueryType;

import java.util.List;

public record OrchestrationPlan(
        String reasoning,
        List<AgentTask> tasks,
        QueryType queryType
) {}