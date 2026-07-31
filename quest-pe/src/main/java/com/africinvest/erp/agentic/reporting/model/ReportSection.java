package com.africinvest.erp.agentic.reporting.model;

import java.io.Serializable;
import java.util.List;

public record ReportSection(
        String title,
        String agentName,
        String focus,
        List<String> subsections
) implements Serializable {}
