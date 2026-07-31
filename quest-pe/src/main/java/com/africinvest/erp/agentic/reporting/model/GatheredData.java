package com.africinvest.erp.agentic.reporting.model;

import java.util.List;
import java.util.Map;

/**
 * The deterministic grounding of a report: one {@code {label: value}} snapshot per entity role
 * (fund, company, deal, investor, committee) plus the chart datasets the data supports. Built in
 * code by {@code IReportDataGatherService} — the domain tools run there, never via the model — and
 * shared by both reporting use cases (template-fill and from-scratch generation).
 *
 * @param snapshots role → flat facts (insertion order is priority; first role is the primary anchor)
 * @param datasets  named chart series (e.g. "Sector allocation" → points), keyed by what they ARE
 */
public record GatheredData(
        Map<String, Map<String, String>> snapshots,
        Map<String, List<DataPoint>> datasets) {

    public static final String ROLE_COMPANY = "company";
    public static final String ROLE_FUND = "fund";
    public static final String ROLE_DEAL = "deal";
    public static final String ROLE_INVESTOR = "investor";
    public static final String ROLE_COMMITTEE = "committee";
    public static final String ROLE_COMPLIANCE = "compliance";
    public static final String ROLE_FUNDRAISING = "fundraising";

    /** The primary anchor role — the first snapshot gathered, or {@code company} when none. */
    public String primaryRole() {
        return snapshots.isEmpty() ? ROLE_COMPANY : snapshots.keySet().iterator().next();
    }
}
