package com.africinvest.erp.agentic.model.portfolio;

import java.util.Date;
import java.util.List;
import java.util.Map;

public record PortfolioDealHistory(
        Map<String, Date> statusTransitionHistory,
        List<String> orderedStatuses
) {}
