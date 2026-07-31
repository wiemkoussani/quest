package com.africinvest.erp.agentic.reporting.descriptor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Wrapper around DynamicAgentCatalogGenerator for backward compatibility.
 *
 * <p>Delegates to the dynamic generator, which derives agent capabilities
 * from tool @Tool annotations instead of hardcoded strings. This makes
 * the catalog maintainable and automatically synchronized with actual tools.
 */
@Component
public class ReportingAgentCatalog {

    private final DynamicAgentCatalogGenerator generator;

    @Autowired
    public ReportingAgentCatalog(DynamicAgentCatalogGenerator generator) {
        this.generator = generator;
    }

    public String formatForOutlinePrompt() {
        return generator.formatForOutlinePrompt();
    }

    public String agentNamesCsv() {
        return generator.agentNamesCsv();
    }

    public Set<String> agentNames() {
        return generator.agentNames();
    }
}
