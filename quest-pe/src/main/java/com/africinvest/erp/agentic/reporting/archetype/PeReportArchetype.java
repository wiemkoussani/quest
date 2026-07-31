package com.africinvest.erp.agentic.reporting.archetype;

import java.util.List;
import java.util.Locale;

/**
 * Curated knowledge base of the common Private Equity report forms and their
 * canonical structure. This is the standard PE-industry reporting map — 6 report
 * families spanning 18 core report types — NOT a specific customer template. It
 * gives the outline planner a "base of thinking" to start from, rather than
 * assembling sections purely from agent capabilities.
 *
 * <p>The planner uses the matched archetype's {@link #scaffold} as a STARTING
 * scaffold only: sections with no backing data are pruned and the structure is
 * adapted to the named entity (scaffold + adapt, never a rigid template).</p>
 *
 * <p>{@link Backing} flags how much real Quest data typically supports a form, so
 * the planner can degrade gracefully (state "not available" rather than estimate)
 * for thinly-backed forms. The enum name is the stable {@code reportType} key the
 * entity-extraction LLM call emits; types are grouped by {@link Family} in the
 * extraction prompt so a weak-model slip stays within the right family.
 * {@link #CUSTOM} is the fallback when nothing matches.</p>
 */
public enum PeReportArchetype {

    // ── Fund performance (high priority) ──────────────────────────────────────
    FUND_NAV_VALUATION(
            "Fund NAV & Valuation Report", Family.FUND_PERFORMANCE, Backing.WELL,
            List.of("nav report", "valuation report", "fund valuation", "net asset value"),
            """
            - Fund Overview (FUND) — fund, vintage, size, status
            - NAV Trajectory (FUND) — current and historical net asset value
            - Holding-Level Valuations (PORTFOLIO/COMPANY) — fair market value per holding
            - Valuation Notes (GENERAL) — methodology context
            """),
    FUND_RETURNS_METRICS(
            "IRR / TVPI / DPI / RVPI Report", Family.FUND_PERFORMANCE, Backing.WELL,
            List.of("performance of fund", "fund performance", "irr", "tvpi", "dpi", "rvpi",
                    "return metrics", "fund returns", "moic", "performance report"),
            """
            - Executive Summary (GENERAL) — headline performance
            - Return Metrics (FUND) — gross/net IRR, TVPI, DPI, RVPI
            - Drivers of Performance (PORTFOLIO/COMPANY) — key contributors
            - Capital Activity (FUND) — calls and distributions to date
            - Outlook (GENERAL)
            """),
    CAPITAL_ACCOUNT_STATEMENT(
            "Capital Account Statement", Family.FUND_PERFORMANCE, Backing.WELL,
            List.of("capital account", "capital statement", "capital account statement"),
            """
            - Statement Overview (GENERAL) — investor, fund, reporting period
            - Commitment Summary (INVESTOR) — total and unfunded commitment
            - Capital Activity (FUND/INVESTOR) — calls, contributions, distributions in period
            - Closing Capital Account Balance (FUND) — NAV attributable to the investor
            """),

    // ── Portfolio monitoring (high priority) ──────────────────────────────────
    PORTFOLIO_KPI_DASHBOARD(
            "Monthly / Quarterly KPI Dashboard", Family.PORTFOLIO_MONITORING, Backing.PARTIAL,
            List.of("kpi dashboard", "kpi report", "operating report", "company kpi",
                    "monthly report", "operating metrics"),
            """
            - Portfolio Overview (PORTFOLIO) — composition and exposure
            - Company KPIs (COMPANY) — revenue, EBITDA, growth per holding
            - Operational Highlights (COMPANY) — employment, milestones
            - Summary (GENERAL)
            """),
    BUDGET_VS_ACTUALS(
            "Budget vs. Actuals (P&L Bridge)", Family.PORTFOLIO_MONITORING, Backing.THIN,
            List.of("budget vs actuals", "budget versus actuals", "p&l bridge", "pnl bridge",
                    "variance report", "budget variance"),
            """
            - Company Overview (COMPANY)
            - Actual Financial Performance (COMPANY) — revenue, EBITDA actuals
            - Variance Commentary (GENERAL) — budget/forecast figures may be unavailable
            - Summary (GENERAL)
            """),
    DEBT_COVENANT_COMPLIANCE(
            "Debt / Covenant Compliance Report", Family.PORTFOLIO_MONITORING, Backing.THIN,
            List.of("covenant compliance", "debt compliance", "covenant report", "leverage report"),
            """
            - Company Overview (COMPANY)
            - Debt Position (COMPANY) — leverage and debt figures where available
            - Covenant Status (GENERAL) — covenant terms may be unavailable
            - Summary (GENERAL)
            """),

    // ── Investor relations / LP (high priority) ───────────────────────────────
    QUARTERLY_LP_REPORT(
            "Quarterly LP Report (ILPA Format)", Family.INVESTOR_RELATIONS, Backing.WELL,
            List.of("lp report", "limited partner", "quarterly lp", "quarterly investor",
                    "investor letter", "ilpa", "lp letter", "lp update", "investor update"),
            """
            - Executive Summary (GENERAL) — period highlights
            - Fund Overview & Strategy (FUND) — vintage, size, strategy, status
            - Performance (FUND) — NAV, IRR, TVPI, DPI, RVPI
            - Capital Account Activity (FUND/INVESTOR) — capital calls, distributions
            - Portfolio Review (PORTFOLIO) — sector & geographic exposure, diversification
            - Portfolio Company Highlights (COMPANY) — material developments per holding
            - Market Environment & Outlook (GENERAL)
            """),
    CAPITAL_CALL_DISTRIBUTION_NOTICE(
            "Capital Call & Distribution Notice", Family.INVESTOR_RELATIONS, Backing.WELL,
            List.of("capital call", "distribution notice", "drawdown notice", "call notice"),
            """
            - Notice Summary (GENERAL) — fund, investor, date
            - Capital Call Detail (FUND/INVESTOR) — amount, due date, purpose
            - Distribution Detail (FUND/INVESTOR) — amount and type
            - Updated Commitment Position (INVESTOR) — remaining unfunded commitment
            """),
    ANNUAL_FUND_REPORT(
            "Annual Fund Report / GAAP Audit", Family.INVESTOR_RELATIONS, Backing.PARTIAL,
            List.of("annual report", "annual fund report", "yearly report", "year-end report",
                    "gaap audit", "audited report", "annual review"),
            """
            - Executive Summary (GENERAL) — year in review
            - Fund Performance (FUND) — full-year NAV, IRR, TVPI, DPI, capital activity
            - Financial Statements Summary (FUND) — financial position and income
            - Portfolio Review (PORTFOLIO/COMPANY)
            - Investment Activity (DEAL) — deals and exits during the year
            - Governance (COMMITTEE) — key committee decisions
            - Outlook (GENERAL)
            """),

    // ── Deal & transaction (deal-phase) ───────────────────────────────────────
    IC_MEMO(
            "Investment Committee Memo (IC Memo)", Family.DEAL_TRANSACTION, Backing.PARTIAL,
            List.of("ic memo", "investment committee memo", "investment memo", "deal memo",
                    "investment committee"),
            """
            - Deal Summary (DEAL) — parties, structure, ticket size, date
            - Target Company (COMPANY) — business, sector, financials
            - Investment Rationale & Terms (DEAL) — thesis, terms, ownership
            - Fund Fit (FUND) — how the deal fits the fund
            - Committee Recommendation (COMMITTEE)
            """),
    DEAL_PIPELINE_TRACKER(
            "Deal Pipeline / Funnel Tracker", Family.DEAL_TRANSACTION, Backing.WELL,
            List.of("deal pipeline", "pipeline tracker", "funnel tracker", "deal funnel",
                    "pipeline report", "deal flow"),
            """
            - Pipeline Overview (DEAL) — active deals by stage
            - Deal-by-Deal Status (DEAL) — stage, sector, target
            - Fundraising Context (FUNDRAISING) — capital available to deploy
            - Summary (GENERAL)
            """),
    POST_ACQUISITION_100_DAY_PLAN(
            "Post-Acquisition 100-Day Plan", Family.DEAL_TRANSACTION, Backing.THIN,
            List.of("100-day plan", "100 day plan", "post-acquisition", "value creation plan",
                    "integration plan"),
            """
            - Company Overview (COMPANY)
            - Investment Thesis (DEAL) — rationale for the acquisition
            - Value-Creation Priorities (GENERAL) — plan items are typically authored manually
            - Summary (GENERAL)
            """),

    // ── Compliance & risk (periodic / ad hoc) ─────────────────────────────────
    REGULATORY_FILING(
            "Form ADV / Regulatory Filing", Family.COMPLIANCE_RISK, Backing.THIN,
            List.of("form adv", "regulatory filing", "regulatory report", "sec filing",
                    "compliance filing"),
            """
            - Firm / Fund Overview (FUND/GENERAL)
            - Regulatory Data Points (COMPLIANCE) — jurisdiction-specific fields may be unavailable
            - Disclosures (COMPLIANCE)
            - Summary (GENERAL)
            """),
    ESG_IMPACT_REPORT(
            "ESG & Impact Report", Family.COMPLIANCE_RISK, Backing.PARTIAL,
            List.of("esg report", "esg & impact", "impact report", "sustainability report",
                    "esg and impact"),
            """
            - ESG Overview (GENERAL) — approach and framework
            - Portfolio ESG Highlights (COMPANY) — ESG actions per holding
            - Impact Metrics (COMPANY/PORTFOLIO) — employment and impact indicators
            - Outlook (GENERAL)
            """),
    FUND_LIQUIDITY_RISK(
            "Fund Liquidity & Risk Report", Family.COMPLIANCE_RISK, Backing.THIN,
            List.of("liquidity report", "risk report", "fund liquidity", "fund risk",
                    "liquidity & risk", "liquidity and risk"),
            """
            - Fund Overview (FUND)
            - Liquidity Position (FUND) — uncalled capital and distributions
            - Risk Factors (GENERAL) — formal risk metrics may be unavailable
            - Summary (GENERAL)
            """),

    // ── Exit & realization (periodic / ad hoc) ────────────────────────────────
    EXIT_RETURNS_MEMO(
            "Exit / Sale Memo & Returns Summary", Family.EXIT_REALIZATION, Backing.PARTIAL,
            List.of("exit memo", "sale memo", "exit report", "returns summary", "exit summary",
                    "realization memo"),
            """
            - Exit Summary (DEAL) — exited company, exit type, date
            - Returns on Exit (FUND/DEAL) — proceeds, MOIC, deal-level IRR
            - Deal Recap (COMPANY) — entry versus exit
            - Conclusion (GENERAL)
            """),
    REALIZED_UNREALIZED_GAIN(
            "Realized vs. Unrealized Gain Report", Family.EXIT_REALIZATION, Backing.PARTIAL,
            List.of("realized vs unrealized", "realized versus unrealized", "realized gain",
                    "unrealized gain", "gain report"),
            """
            - Overview (GENERAL)
            - Realized Gains (FUND/PORTFOLIO) — distributions and exits
            - Unrealized Gains (PORTFOLIO/COMPANY) — current fair value versus cost
            - Summary (GENERAL)
            """),
    MOIC_ATTRIBUTION(
            "MOIC Attribution Analysis", Family.EXIT_REALIZATION, Backing.PARTIAL,
            List.of("moic attribution", "attribution analysis", "multiple attribution",
                    "value attribution"),
            """
            - Overview (GENERAL)
            - Fund-Level MOIC (FUND)
            - Attribution by Holding (COMPANY/PORTFOLIO) — contribution to the multiple
            - Summary (GENERAL)
            """),

    /** Fallback — request matched no specific PE report form; plan from capabilities and data. */
    CUSTOM(
            "Custom / General Report", Family.GENERAL, Backing.WELL,
            List.of(),
            """
            No specific PE report form was matched. Build the outline from the available
            agent capabilities and confirmed data, following a logical flow:
            Introduction → Context → Core Analysis → Forward-looking → Conclusion.
            """);

    /** The six PE report families (plus GENERAL for the CUSTOM fallback). */
    public enum Family {
        FUND_PERFORMANCE("Fund Performance"),
        PORTFOLIO_MONITORING("Portfolio Monitoring"),
        INVESTOR_RELATIONS("Investor Relations (LP)"),
        DEAL_TRANSACTION("Deal & Transaction"),
        COMPLIANCE_RISK("Compliance & Risk"),
        EXIT_REALIZATION("Exit & Realization"),
        GENERAL("General");

        private final String label;
        Family(String label) { this.label = label; }
        public String label() { return label; }
    }

    /** How much real Quest data typically backs a report form. */
    public enum Backing { WELL, PARTIAL, THIN }

    private final String label;
    private final Family family;
    private final Backing backing;
    private final List<String> keywords;
    private final String scaffold;

    PeReportArchetype(String label, Family family, Backing backing, List<String> keywords, String scaffold) {
        this.label = label;
        this.family = family;
        this.backing = backing;
        this.keywords = keywords;
        this.scaffold = scaffold;
    }

    public String label() {
        return label;
    }

    public Family family() {
        return family;
    }

    public String scaffold() {
        return scaffold;
    }

    /**
     * Lists every report type grouped under its family, for the extraction prompt.
     * Grouping keeps a weak-model misclassification within the right family, where
     * the scaffolds are similar.
     */
    public static String keysGroupedByFamily() {
        StringBuilder sb = new StringBuilder();
        for (Family fam : Family.values()) {
            if (fam == Family.GENERAL) continue; // CUSTOM is described separately
            sb.append(fam.label()).append(":\n");
            for (PeReportArchetype a : values()) {
                if (a.family == fam) {
                    sb.append("  - ").append(a.name()).append(" — ").append(a.label).append("\n");
                }
            }
        }
        sb.append("Fallback:\n  - CUSTOM — no specific form fits (general or open-ended request)\n");
        return sb.toString();
    }

    /**
     * Resolve an archetype from the LLM-emitted {@code reportType} key, falling back
     * to keyword matching against the free-form subject, then to {@link #CUSTOM}.
     */
    public static PeReportArchetype resolve(String reportType, String subject) {
        if (reportType != null && !reportType.isBlank()) {
            String key = reportType.trim().toUpperCase(Locale.ROOT);
            for (PeReportArchetype a : values()) {
                if (a.name().equals(key)) return a;
            }
        }
        if (subject != null && !subject.isBlank()) {
            String lower = subject.toLowerCase(Locale.ROOT);
            for (PeReportArchetype a : values()) {
                for (String kw : a.keywords) {
                    if (lower.contains(kw)) return a;
                }
            }
        }
        return CUSTOM;
    }

    /** Renders the matched archetype as a scaffold block for the outline system prompt. */
    public String formatForOutlinePrompt() {
        StringBuilder sb = new StringBuilder();
        sb.append("REPORT FAMILY: ").append(family.label()).append("\n");
        sb.append("REPORT FORM: ").append(label).append("\n\n");
        // No unavailability vocabulary here: the scaffold is availability-adjusted IN CODE before
        // it reaches the prompt (ReportingOutlineServiceImpl.pruneOutlineFormText), so the planner
        // only ever sees fillable topics and is never told what is missing.
        sb.append("CANONICAL STRUCTURE (use as a STARTING scaffold — adapt it to the named ")
          .append("entity):\n").append(scaffold);
        if (backing == Backing.THIN) {
            sb.append("\nNOTE: keep the outline compact for this report form — only propose ")
              .append("sections the scaffold and agent capabilities clearly cover.\n");
        }
        return sb.toString();
    }
}
