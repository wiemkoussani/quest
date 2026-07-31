package com.africinvest.erp.agentic.reporting.descriptor;

import com.africinvest.erp.agentic.agent.AgentName;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Stream;

/**
 * Maps each reporting agent to its tools and metadata.
 *
 * Tool wiring is driven by {@link ReportingToolProvider} implementations discovered via Spring.
 * Adding a new tool to reporting requires only creating a new provider — no changes here.
 */
@Component
public class AgentToolRegistry {

    private final Map<AgentName, Object[]> agentToolInstances;
    private final Map<AgentName, Class<?>[]> agentToolClasses;

    public AgentToolRegistry(List<ReportingToolProvider> providers) {
        Map<AgentName, List<Object>> instancesBuilder = new LinkedHashMap<>();
        Map<AgentName, List<Class<?>>> classesBuilder = new LinkedHashMap<>();

        for (ReportingToolProvider provider : providers) {
            for (AgentName agent : provider.supportedAgents()) {
                instancesBuilder.computeIfAbsent(agent, k -> new ArrayList<>())
                        .addAll(Arrays.asList(provider.tools()));
                classesBuilder.computeIfAbsent(agent, k -> new ArrayList<>())
                        .addAll(Arrays.asList(provider.toolClasses()));
            }
        }

        this.agentToolInstances = new LinkedHashMap<>();
        this.agentToolClasses = new LinkedHashMap<>();
        for (AgentName agent : AgentName.values()) {
            agentToolInstances.put(agent, instancesBuilder.getOrDefault(agent, List.of()).toArray());
            agentToolClasses.put(agent, classesBuilder.getOrDefault(agent, List.of()).toArray(Class<?>[]::new));
        }
    }

    /** Returns tool instances for a given agent, for use in model calls. */
    public Object[] getTools(AgentName agent) {
        return agentToolInstances.getOrDefault(agent, new Object[]{});
    }

    /** Returns tool interface classes for a given agent, used to reflect @Tool annotations. */
    public Class<?>[] getToolClasses(AgentName agent) {
        return agentToolClasses.getOrDefault(agent, new Class<?>[]{});
    }

    /** Returns a brief one-line summary for the agent (used in outline prompt). */
    public String getAgentSummary(AgentName agent) {
        return switch (agent) {
            case FUND -> "FUND — fund-scoped content for a single named fund.";
            case DEAL -> "DEAL — deal-level content (single deal or filtered deal flow).";
            case COMPANY -> "COMPANY — company-level content (portfolio companies and other company entities).";
            case PORTFOLIO -> "PORTFOLIO — portfolio-level analytics and exposure.";
            case COMMITTEE -> "COMMITTEE — governance and decision-trail content.";
            case CONTACT -> "CONTACT — individual contacts and stakeholder relationships.";
            case INVESTOR -> "INVESTOR — LP-side content (investors and their commitments).";
            case FUNDRAISING -> "FUNDRAISING — system-wide fundraising-pipeline content.";
            case GENERAL -> "GENERAL — narrative glue only.";
            case COMPLIANCE -> "COMPLIANCE — compliance rules and alerts content , creation and edit";
            case REPORT -> "REPORT — report generation based on report discussion";
            default -> "GENERAL — narrative glue only.";
        };
    }

    /** Returns routing notes for the agent (used in outline prompt). */
    public String getRoutingNotes(AgentName agent) {
        return switch (agent) {
            case FUND -> "Use FUND only for metrics that are properties of the fund itself (NAV, IRR, capital structure, fundraising for that fund). Portfolio company details go to COMPANY. Portfolio analytics go to PORTFOLIO. Deal-level details go to DEAL.";
            case FUNDRAISING -> "Use FUNDRAISING ONLY when fundraising content spans multiple funds with no specific fund named. If a single fund is named, route fundraising sections to FUND instead.";
            case GENERAL -> "Use GENERAL for the introduction, executive summary, and conclusion of every report. Never use GENERAL for sections that display actual data — those must go to a domain agent.";
            case PORTFOLIO -> "Use PORTFOLIO for cross-portfolio views (sector mix, geographic exposure, diversification). For a single named company's data, use COMPANY instead.";
            case COMPANY -> "Use COMPANY whenever you need financials, documents, or operational data for a specific portfolio company. FUND.getFundPortfolio lists companies; COMPANY provides their details.";
            case COMMITTEE -> "COMMITTEE handles committee meeting records, decisions, voting, and governance audit trail only. Fund investor notices, fund alerts, and fund follow-ups are FUND capabilities — never route those to COMMITTEE.";
            default -> "";
        };
    }
}
