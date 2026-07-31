package com.africinvest.erp.service.ai.reporting;

import com.africinvest.erp.agentic.reporting.model.ExtractedEntities;
import com.africinvest.erp.agentic.reporting.model.GatheredData;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Deterministic grounding for both reporting use cases: gathers a clean {@code {label: value}}
 * snapshot per extracted entity (and the chart datasets the data supports) by calling the domain
 * tools in code — never via the weak model. Replaces the model freely tool-calling on raw JSON,
 * which is the root cause of cross-section contradictions and hallucinated figures.
 */
public interface IReportDataGatherService {

    /** Gathers one snapshot per entity in scope, in an isolated read-only transaction. */
    GatheredData gather(ExtractedEntities extracted);

    /**
     * As {@link #gather(ExtractedEntities)}, plus system-wide snapshots (compliance, fundraising)
     * for the agents the report actually uses — so those report families get grounded data too.
     */
    GatheredData gather(ExtractedEntities extracted, Set<String> agents);

    /**
     * Recovers entities the weak extractor dropped, by matching the subject text against the real
     * catalogs (fund, company, deal, investor) — never a guess. Keeps grounding general when the
     * model intermittently returns empty entity arrays for a clear request.
     */
    ExtractedEntities recover(ExtractedEntities extracted, String subject);

    /**
     * Compact per-company profiles for the named fund's portfolio, built from the portfolio rows
     * alone (no per-company tool calls) — feeds the COMPANY/PORTFOLIO sections of a fund report.
     * Empty list when the fund has no resolvable portfolio.
     */
    List<Map<String, String>> gatherPortfolioCompanies(String fund);

    /**
     * Pre-probes, in code, which report topics the extracted entities actually have backing data for
     * (e.g. fund returns, capital activity, portfolio composition, per-company performance). Returns a
     * compact {@code {topic: availability note}} map the outline planner injects so it never proposes a
     * section the data cannot fill. Empty when nothing is resolvable. Runs in the isolated read-only
     * transaction, like {@link #gather}.
     */
    Map<String, String> probeAvailability(ExtractedEntities extracted);
}
