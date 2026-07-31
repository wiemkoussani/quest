package com.africinvest.erp.agentic.reporting.descriptor;

import com.africinvest.erp.agentic.agent.AgentName;

import java.util.Set;

/**
 * Declares which tools a reporting agent section needs, and which agents those tools serve.
 *
 * Add a new implementation whenever a new infrastructure tool needs to participate in report generation.
 * The registry auto-discovers all implementations via Spring — no switch cases or hardcoded wiring required.
 */
public interface ReportingToolProvider {

    /** The agents this provider supplies tools for. */
    Set<AgentName> supportedAgents();

    /** Tool bean instances passed to the model during section generation. */
    Object[] tools();

    /** Tool interface classes used to reflect @Tool annotations for the outline prompt catalog. */
    Class<?>[] toolClasses();
}
