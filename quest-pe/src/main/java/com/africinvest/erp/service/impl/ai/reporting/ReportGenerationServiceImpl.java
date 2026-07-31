package com.africinvest.erp.service.impl.ai.reporting;

import com.africinvest.erp.agentic.reporting.model.OutlineDto;
import com.africinvest.erp.agentic.reporting.model.ReportSection;
import com.africinvest.erp.agentic.reporting.model.ExtractedEntities;
import com.africinvest.erp.agentic.reporting.model.GatheredData;
import com.africinvest.erp.agentic.reporting.model.DataPoint;
import com.africinvest.erp.agentic.reporting.template.TemplateStyleConfig;

import com.africinvest.erp.agentic.reporting.prompt.ReportingPrompt;
import com.africinvest.erp.dto.ai.reporting.ReportEditResponseDto;
import com.africinvest.erp.service.ai.reporting.IReportGenerationService;
import com.africinvest.erp.service.ai.reporting.IReportDataGatherService;
import com.africinvest.erp.service.ai.reporting.IEntityExtractorService;
import com.africinvest.erp.service.ai.reporting.ITemplateRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ReportGenerationServiceImpl implements IReportGenerationService {

    private final ChatClient simpleChatClient;
    private final ITemplateRegistry templateRegistry;
    private final ObjectMapper objectMapper;
    private final IReportDataGatherService gatherService;
    private final IEntityExtractorService entityExtractor;

    public ReportGenerationServiceImpl(
            @Qualifier("simpleChatClient") ChatClient simpleChatClient,
            ITemplateRegistry templateRegistry,
            ObjectMapper objectMapper,
            IReportDataGatherService gatherService,
            IEntityExtractorService entityExtractor) {
        this.simpleChatClient = simpleChatClient;
        this.templateRegistry = templateRegistry;
        this.objectMapper = objectMapper;
        this.gatherService = gatherService;
        this.entityExtractor = entityExtractor;
    }

    @Override
    public String generateHtmlReport(OutlineDto outline, String templateId, String reportTitle) {
        TemplateStyleConfig template = templateRegistry.getTemplate(templateId);
        log.info("Generating HTML report with template: {}", templateId);

        ReportContext ctx = buildReportContext(reportTitle, outline);
        List<SectionContent> sections = dropEmptySections(outline.sections().stream()
            .map(section -> generateSectionContent(section, reportTitle, ctx))
            .collect(Collectors.toList()));

        return buildHtmlDocument(reportTitle, sections, template);
    }

    /**
     * Grounded section generation: the section is written from a pre-gathered fact SLICE only —
     * no tool-calling, no raw JSON. One snapshot is the single source of truth for the whole report,
     * so sections can no longer contradict each other or miscount, and a numeric guard rejects any
     * figure the model invents. Sections with no backing data (GENERAL, or a data agent the gather
     * found nothing for) fall back to structural narrative prose.
     */
    private SectionContent generateSectionContent(ReportSection section, String reportTitle, ReportContext ctx) {
        log.info("Generating content for section: {} (agent: {})", section.title(), section.agentName());
        try {
            String agent = section.agentName() == null ? "" : section.agentName().toUpperCase();
            boolean narrativeAgent = agent.isEmpty() || agent.equals("GENERAL");
            // PORTFOLIO / portfolio-list COMPANY prose is a brief composition note — their figures live
            // in the table and charts below — so model-written subsections there only invite invented
            // ranking/geography prose the fact slice can't support. Suppress them for those agents.
            List<String> subs = proseSubsections(section, ctx);
            String content;
            boolean redundantFallback = false;
            boolean duplicateSlice = false;
            boolean dropSection = false;
            boolean suppressExtras = false;
            if (narrativeAgent) {
                String digest = headlineDigest(ctx);
                if (isTechnicalNotesSection(section) && !isExecutiveSummary(section)) {
                    // A GENERAL section the planner titled as a technical/methodology note ("Valuation
                    // Methodology & Notes", "Accounting Policies", "Basis of Preparation"): GENERAL is
                    // narrative glue with NO gathered data, and methodology/accounting facts are never
                    // gathered, so the weak model can only FABRICATE specific practices ("valuations
                    // derived from DCF models / third-party appraisals / fair-value measurement"). There
                    // is nothing grounded to say — emit nothing and drop the section (vs. exec summary /
                    // intro / outlook / conclusion, which are legitimate qualitative glue and kept).
                    content = "";
                    dropSection = true;
                } else if (isExecutiveSummary(section) && !digest.isBlank()) {
                    // Ground the executive summary in the report's REAL headline facts (same guard as a
                    // data section), so it summarises actual figures instead of inventing them. Strip the
                    // focus first so any catalog/example bait the outline injected can't lead the model.
                    String grounded = groundedAttempts(section, digest, subs);
                    content = grounded != null
                            ? stripDisallowedSentences(stripEchoedLabels(grounded, digest))
                            : factsFallback(subs, digest);
                } else {
                    // Outlook / Conclusion / Introduction: genuinely no data. Keep it narrative, but (a)
                    // strip figures AND parenthetical examples the outline injected into the focus (e.g.
                    // a baited "(e.g., Healthcare)"), and (b) hand the entity's IDENTITY facts (fund type,
                    // currency, vintage) so the model can't invent a sector/strategy the fund doesn't have.
                    // The event-claim scrub applies to THIS path only: a narrative section has no pipeline
                    // data, so "scheduled"/"pending"/"underway" is always invented — while a grounded
                    // section may legitimately restate a fact-backed status.
                    content = stripDisallowedSentences(stripUnfoundedEventClaims(
                            callNarrative(withStrippedFocus(section), reportTitle, subs, identityDigest(ctx))));
                }
            } else {
                String facts = factsForSection(section, ctx);
                if (isUngroundedStatementSection(section, facts)) {
                    // Section titled as an IFRS-style financial statement (statement of financial
                    // position, balance sheet, cash-flow statement, comprehensive income, changes in
                    // net assets) but the gather holds no such statement data. Without this guard the
                    // agent's generic slice is relabelled AS the statement — e.g. the PORTFOLIO holdings
                    // roster rendered under "Financial Position" ("the financial position shows … 13
                    // portfolio companies"). Degrade honestly and suppress extras so the holdings
                    // table/charts don't land under a statement heading (a later, correctly-titled
                    // PORTFOLIO section then carries them, since this section didn't consume the slice).
                    content = notAvailable(subs);
                    suppressExtras = true;
                } else if (facts.isBlank()) {
                    // Data section with no gathered data → state it plainly, never fabricate narrative.
                    content = notAvailable(subs);
                } else if (!ctx.renderedSlices().add(facts.strip())) {
                    // An earlier section already presented this exact fact slice. A second rendering
                    // only duplicates coverage — e.g. a mislabelled INVESTOR section whose focus said
                    // "returns" re-emitting the fund metric slice, or a second PORTFOLIO section
                    // repeating the holdings note. Emit nothing; the empty section is dropped before
                    // assembly so no orphan heading or TOC entry survives.
                    content = "";
                    duplicateSlice = true;
                } else {
                    // A subsection header the fact slice cannot back ("Key Lifecycle Dates" over a
                    // slice of capital totals) would caption prose about something else — drop it.
                    subs = supportedSubsections(subs, facts);
                    String grounded = groundedAttempts(section, facts, subs);
                    if (grounded == null) {
                        log.info("Section '{}' grounding guard tripped — using deterministic fact rendering",
                                section.title());
                        content = factsFallback(subs, facts);
                        redundantFallback = true;
                    } else {
                        content = stripDisallowedSentences(stripEchoedLabels(grounded, facts));
                    }
                }
            }
            // A duplicate-slice section (prose already suppressed above) must not re-render its extras
            // either — the key-value table would restate the exact fund slice an earlier section already
            // showed. Charts are separately de-duplicated via usedDatasets, so skipping the call here
            // costs nothing. This is what fully drops a mislabelled second metrics/overview section
            // (e.g. an "Outlook" the planner routed to FUND) rather than leaving it as a bare table.
            String extras = (duplicateSlice || dropSection || suppressExtras) ? "" : buildSectionExtras(section, ctx);
            if (redundantFallback && extras.contains("<table")) {
                // The extras table restates the exact same fact slice — rendering the fallback list
                // above it printed every figure twice. One rendering is enough; the table reads better.
                content = subs.isEmpty() ? "" : "## " + subs.get(0);
            }
            if (!duplicateSlice && !dropSection && (content == null || content.isBlank()) && extras.isBlank()) {
                content = notAvailable(subs);
            }
            content = sanitizeHeadings(content == null ? "" : content, section.title(), subs);
            return new SectionContent(section.title(), content, subs, extras);
        } catch (Exception e) {
            log.warn("Failed to generate content for section: {}", section.title(), e);
            return new SectionContent(section.title(),
                    "Content generation failed for this section.", section.subsections(), "");
        }
    }

    // -------------------------------------------------------------------------
    // Visual extras — grounded tables and charts, built in code (no model)
    // -------------------------------------------------------------------------

    /**
     * Builds a section's visual extras. The DATA SHAPE chooses the form — a label→number distribution
     * becomes a chart (pie for parts-of-a-whole, bar for magnitudes), an atomic label:value slice
     * becomes a key-value table, a list of records a holdings table — while the section's DOMAIN
     * (agent) chooses placement. Everything is rendered from real figures in code; the model never
     * produces a number, a row, or a slice. Each dataset is charted once across the whole report.
     */
    private String buildSectionExtras(ReportSection section, ReportContext ctx) {
        String agent = section.agentName() == null ? "" : section.agentName().toUpperCase();
        Map<String, Map<String, String>> snaps = ctx.gathered().snapshots();
        Map<String, List<DataPoint>> datasets = ctx.gathered().datasets();
        StringBuilder sb = new StringBuilder();
        switch (agent) {
            case "PORTFOLIO" -> {
                // Like each chart dataset, the holdings table is shown ONCE per report — a second
                // PORTFOLIO section (e.g. "Top Performers" after "Composition") repeating the same
                // 13 rows adds nothing for the reader.
                if (ctx.usedDatasets().add(COMPANIES_TABLE_KEY)) {
                    sb.append(companiesTable(ctx.portfolioCompanies()));
                }
                sb.append(allCharts(datasets, ctx.usedDatasets()));   // sector/country/investment …
            }
            case "COMPANY" -> {
                boolean companyCentric = snaps.get(GatheredData.ROLE_COMPANY) != null
                        && !snaps.get(GatheredData.ROLE_COMPANY).isEmpty();
                if (companyCentric) {
                    sb.append(allCharts(datasets, ctx.usedDatasets()));   // e.g. shareholding pie
                } else if (ctx.usedDatasets().add(COMPANIES_TABLE_KEY)) {
                    sb.append(companiesTable(ctx.portfolioCompanies()));
                }
            }
            case "FUND" -> {
                // Atomic metric/capital slices read best as a compact key-value table.
                String topic = fundTopic(section);
                if (topic.equals("METRICS") || topic.equals("CAPITAL")) {
                    sb.append(keyValueTable(sectionFundSlice(section, snaps.get(GatheredData.ROLE_FUND))));
                }
            }
            default -> { /* narrative / other sections stay prose-only */ }
        }
        return sb.toString();
    }

    /** Sentinel in {@code usedDatasets} marking that the holdings table has been rendered. */
    private static final String COMPANIES_TABLE_KEY = "__companies-table__";

    /** Charts every not-yet-used dataset, kind chosen from the data; marks each used so it shows once. */
    private String allCharts(Map<String, List<DataPoint>> datasets, Set<String> used) {
        if (datasets == null || datasets.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, List<DataPoint>> e : datasets.entrySet()) {
            if (used.contains(e.getKey())) continue;
            String img = chartImg(e.getKey(), chartKindFor(e.getKey(), e.getValue()), datasets);
            if (!img.isBlank()) {
                sb.append(img);
                used.add(e.getKey());
            }
        }
        return sb.toString();
    }

    /**
     * Chart kind from the data's shape. Default to PIE — these datasets are parts-of-a-whole
     * (sector/country/company composition, holdings per vintage year) and read best as a pie.
     * Fall back to BAR only when the data CANNOT be a pie: any negative value, since a pie can only
     * represent non-negative shares of a whole (e.g. a gross-IRR ranking that includes losses — a
     * negative slice would otherwise be clamped to a misleading 0%).
     */
    private static String chartKindFor(String name, List<DataPoint> data) {
        if (data != null) {
            for (DataPoint p : data) {
                if (p.value() < 0) return "BAR";
            }
        }
        return "PIE";
    }

    /** Compact two-column key-value table for an atomic fact slice; empty when there is nothing to show. */
    private String keyValueTable(Map<String, String> facts) {
        if (facts == null || facts.isEmpty()) return "";
        StringBuilder t = new StringBuilder();
        t.append("      <table style=\"border-collapse:collapse;width:60%;margin:14px 0;font-size:0.9em;\">\n");
        t.append("        <tbody>\n");
        facts.forEach((k, v) -> t.append("          <tr><td style=\"border:1px solid #ccc;padding:6px 10px;")
                .append("background:#f7f7f7;font-weight:600;\">").append(escapeHtml(k))
                .append("</td><td style=\"border:1px solid #ccc;padding:6px 10px;\">").append(escapeHtml(v))
                .append("</td></tr>\n"));
        t.append("        </tbody>\n      </table>\n");
        return t.toString();
    }

    /** A grounded HTML table of the fund's portfolio companies; empty when there are none.
     *  A column no company has a value for (e.g. sector never recorded) is dropped entirely
     *  rather than rendered as a dash for every row. */
    private String companiesTable(List<Map<String, String>> companies) {
        if (companies == null || companies.isEmpty()) return "";
        String[] headers = {"Company", "Sector", "Country", "Investment", "Year"};
        String[] keys = {"Company name", "Sector", "Country", "Total investment", "Year of investment"};
        boolean[] hasData = new boolean[keys.length];
        for (Map<String, String> c : companies) {
            for (int i = 0; i < keys.length; i++) {
                if (!blankValue(c.get(keys[i]))) hasData[i] = true;
            }
        }
        StringBuilder t = new StringBuilder();
        t.append("      <table style=\"border-collapse:collapse;width:100%;margin:14px 0;font-size:0.9em;\">\n");
        t.append("        <thead><tr>\n");
        for (int i = 0; i < headers.length; i++) {
            if (!hasData[i]) continue;
            t.append("          <th style=\"border:1px solid #ccc;padding:6px 10px;background:#f0f0f0;text-align:left;\">")
             .append(headers[i]).append("</th>\n");
        }
        t.append("        </tr></thead>\n        <tbody>\n");
        for (Map<String, String> c : companies) {
            t.append("          <tr>\n");
            for (int i = 0; i < keys.length; i++) {
                if (!hasData[i]) continue;
                t.append("            <td style=\"border:1px solid #ccc;padding:6px 10px;\">")
                 .append(escapeHtml(c.getOrDefault(keys[i], "—"))).append("</td>\n");
            }
            t.append("          </tr>\n");
        }
        t.append("        </tbody>\n      </table>\n");
        return t.toString();
    }

    /** True when a table cell value is absent or a bare placeholder. */
    private static boolean blankValue(String v) {
        return v == null || v.isBlank() || v.trim().equals("—");
    }

    /** Renders a gathered dataset to a base64 PNG chart embedded as an &lt;img&gt;; empty when absent. */
    private String chartImg(String datasetName, String kind, Map<String, List<DataPoint>> datasets) {
        if (datasets == null) return "";
        List<DataPoint> data = datasets.get(datasetName);
        if (data == null || data.size() < 2) return "";
        try {
            byte[] png = ChartImage.renderPng(kind, data, 560, 360);
            if (png == null || png.length == 0) return "";
            String b64 = java.util.Base64.getEncoder().encodeToString(png);
            return "      <div style=\"margin:14px 0;\">\n"
                    + "        <h4>" + escapeHtml(datasetName) + "</h4>\n"
                    + "        <img alt=\"" + escapeHtml(datasetName) + "\" style=\"max-width:100%;height:auto;\""
                    + " src=\"data:image/png;base64," + b64 + "\"/>\n"
                    + "      </div>\n";
        } catch (Exception e) {
            log.warn("Chart render failed for dataset '{}': {}", datasetName, e.getMessage());
            return "";
        }
    }

    /**
     * Per-report grounding, gathered ONCE: resolve+recover the entities from the title, then snapshot
     * them — including the system-wide domains (compliance, fundraising) the outline's agents use.
     */
    private ReportContext buildReportContext(String reportTitle, OutlineDto outline) {
        // Ground on the STABLE subject the outline was built for — NOT the display title, which is
        // free-form LLM text that can drift to the wrong entity (e.g. a fund's management company)
        // and would otherwise silently re-point the entire report. Fall back to the title for legacy
        // payloads that carry no subject.
        String groundingSubject = (outline.subject() != null && !outline.subject().isBlank())
                ? outline.subject() : reportTitle;
        ExtractedEntities extracted = gatherService.recover(
                entityExtractor.extract(groundingSubject == null ? "" : groundingSubject), groundingSubject);
        Set<String> agents = outline.sections().stream()
                .map(s -> s.agentName() == null ? "" : s.agentName().toUpperCase())
                .collect(Collectors.toSet());
        GatheredData gathered = gatherService.gather(extracted, agents);
        String fund = (extracted.funds() != null && !extracted.funds().isEmpty())
                ? extracted.funds().get(0) : null;
        List<Map<String, String>> companies = fund == null
                ? List.of() : gatherService.gatherPortfolioCompanies(fund);
        log.info("Report grounding: roles={}, portfolioCompanies={}",
                gathered.snapshots().keySet(), companies.size());
        return new ReportContext(extracted, gathered, companies,
                new java.util.HashSet<>(), new java.util.HashSet<>());
    }

    /** Selects the snapshot slice a section's agent may use — the section's single source of truth. */
    private String factsForSection(ReportSection section, ReportContext ctx) {
        String agent = section.agentName() == null ? "" : section.agentName().toUpperCase();
        Map<String, Map<String, String>> snaps = ctx.gathered().snapshots();
        switch (agent) {
            case "FUND" -> {
                return renderFacts(sectionFundSlice(section, snaps.get(GatheredData.ROLE_FUND)));
            }
            case "PORTFOLIO" -> {
                // Investment / sector / geographic figures are shown below as a table and charts, so
                // the prose stays a brief composition note (count + names) and never restates raw numbers.
                return renderFacts(filterKeys(snaps.get(GatheredData.ROLE_FUND),
                        "Number of portfolio companies", "Portfolio companies"));
            }
            case "COMPANY" -> {
                // A company-centric report → the named company's own snapshot. A fund report (no
                // company named) → the fund's portfolio companies. Generalises beyond fund reports.
                Map<String, String> company = snaps.get(GatheredData.ROLE_COMPANY);
                if (company != null && !company.isEmpty()) return renderFacts(company);
                return renderCompanies(ctx.portfolioCompanies());
            }
            case "DEAL" -> {
                // A deal-centric report (e.g. IC memo) → the named deal's snapshot; otherwise the
                // fund's holdings as the deal-activity proxy.
                Map<String, String> deal = snaps.get(GatheredData.ROLE_DEAL);
                if (deal != null && !deal.isEmpty()) return renderFacts(deal);
                return renderCompanies(ctx.portfolioCompanies());
            }
            case "INVESTOR" -> {
                Map<String, String> inv = snaps.get(GatheredData.ROLE_INVESTOR);
                if (inv != null && !inv.isEmpty()) return renderFacts(inv);
                Map<String, String> fundInv = filterKeys(snaps.get(GatheredData.ROLE_FUND),
                        "Investors", "Number of investors");
                if (!fundInv.isEmpty()) return renderFacts(fundInv);
                // The planner sometimes hands a FUND topic to INVESTOR ("Capital Activity — Calls &
                // Distributions" with a focus about "Investor IPAE"). With no investor data at all,
                // a section whose TITLE signals fund metrics/capital falls through to the fund slice
                // — the facts exist; only the agent label was wrong.
                String t = bucketText(section);
                if (wantsMetrics(t) || wantsCapital(t)) {
                    return renderFacts(sectionFundSlice(section, snaps.get(GatheredData.ROLE_FUND)));
                }
                return "";
            }
            case "COMMITTEE" -> {
                return renderFacts(snaps.get(GatheredData.ROLE_COMMITTEE));
            }
            case "COMPLIANCE" -> {
                return renderFacts(snaps.get(GatheredData.ROLE_COMPLIANCE));
            }
            case "FUNDRAISING" -> {
                return renderFacts(snaps.get(GatheredData.ROLE_FUNDRAISING));
            }
            default -> {
                return "";   // GENERAL and anything else → narrative-only
            }
        }
    }

    private static String renderFacts(Map<String, String> facts) {
        if (facts == null || facts.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        facts.forEach((k, v) -> sb.append(k).append(": ").append(v).append('\n'));
        return sb.toString().trim();
    }

    /** Fund-fact buckets so each FUND section gets only its own facts (no profile re-dump). */
    private static final Set<String> FUND_METRIC_KEYS = Set.of(
            "Gross IRR", "Realized gross IRR", "Unrealized gross IRR",
            "Cost multiple", "Realized cost multiple", "Unrealized cost multiple",
            "TVPI (derived)", "DPI (derived)", "RVPI (derived)",
            "Fair market value", "Realized proceeds", "Dividends and interests",
            "Capital gain", "Realized capital gain", "Unrealized capital gain",
            "Total invested", "Committed capital", "Companies invested", "Companies exited",
            "Percent divested", "Percent held", "Valuation method");
    private static final Set<String> FUND_CAPITAL_KEYS = Set.of(
            "Number of capital movements", "Total capital called", "Total distributed",
            "Number of drawdown notices");

    private static String sectionText(ReportSection section) {
        return ((section.title() == null ? "" : section.title()) + " "
                + (section.focus() == null ? "" : section.focus())).toLowerCase();
    }

    /** Bucket routing reads the TITLE first: the title names what the section IS, while the focus is
     *  chatty planner text that can mention other topics in passing (e.g. a capital-activity focus
     *  ending "…despite missing return metrics") and pull a foreign bucket into the slice — which
     *  then re-renders facts another section already carries. The focus is only consulted when the
     *  title signals no bucket at all (e.g. a vague "Fund Overview" whose focus asks for IRR). */
    private static String bucketText(ReportSection section) {
        String title = section.title() == null ? "" : section.title().toLowerCase();
        if (wantsMetrics(title) || wantsCapital(title)) return title;
        return sectionText(section);
    }

    /** The section asks for fund return/performance metrics (NAV, IRR, multiples, DPI…). */
    private static boolean wantsMetrics(String t) {
        return t.contains("nav") || t.contains("irr") || t.contains("tvpi") || t.contains("dpi")
                || t.contains("rvpi") || t.contains("moic") || t.contains("multiple")
                || t.contains("performance") || t.contains("return") || t.contains("metric");
    }

    /** The section asks for capital activity (calls, distributions, drawdowns, cashflows). */
    private static boolean wantsCapital(String t) {
        return t.contains("capital call") || t.contains("distribution") || t.contains("drawdown")
                || t.contains("cash flow") || t.contains("cashflow") || t.contains("capital account")
                || t.contains("capital activity") || t.contains("capital movement");
    }

    /** GENERAL sections the planner titles as a technical/methodology note — no gathered data backs
     *  them, so the model can only fabricate specific practices. Distinct from the legitimate narrative
     *  glue (executive summary / introduction / outlook / conclusion), which is kept. */
    private static final Pattern TECHNICAL_NOTES_TITLE = Pattern.compile(
            "(?i)methodolog|accounting polic|basis of preparation|valuation note|technical note|"
            + "\\bnotes?\\s+(to|on|&|and)\\b|\\bdisclosure");

    private static boolean isTechnicalNotesSection(ReportSection section) {
        String title = section.title() == null ? "" : section.title();
        return TECHNICAL_NOTES_TITLE.matcher(title).find();
    }

    /** IFRS-style financial-statement section titles. The reporting gather never collects statement
     *  data (assets/liabilities/cash/net assets), so a section titled this way would otherwise render
     *  its agent's generic slice AS the statement (the portfolio roster shown as "financial position"). */
    private static final Pattern STATEMENT_TITLE = Pattern.compile(
            "(?i)financial position|balance sheet|statement of cash|cash[- ]?flow statement|"
            + "comprehensive income|changes in net assets|statement of financial");

    /** True when the section is titled as a financial statement but its resolved slice carries none of
     *  the corresponding statement vocabulary — i.e. the data to fill it was never gathered. */
    private static boolean isUngroundedStatementSection(ReportSection section, String facts) {
        String title = section.title() == null ? "" : section.title();
        if (!STATEMENT_TITLE.matcher(title).find()) return false;
        String low = facts == null ? "" : facts.toLowerCase();
        return !(low.contains("assets") || low.contains("liabilit")
                || low.contains("net asset") || low.contains("cash"));
    }

    /** Slices the fund snapshot to the section's topic(s). A section may legitimately cover BOTH
     *  performance metrics AND capital activity (e.g. "Fund Performance & Capital Activity"); when it
     *  signals both it receives the UNION of both buckets rather than only the first — otherwise the
     *  capital figures would be silently dropped. A section that signals neither gets the OVERVIEW
     *  (everything that is neither a metric nor a capital key: profile / identity / terms). */
    private static Map<String, String> fundSlice(ReportSection section, Map<String, String> fund) {
        if (fund == null || fund.isEmpty()) return Map.of();
        String t = bucketText(section);
        boolean metrics = wantsMetrics(t), capital = wantsCapital(t);
        Map<String, String> out = new java.util.LinkedHashMap<>();
        if (metrics || capital) {
            fund.forEach((k, v) -> {
                if ((metrics && FUND_METRIC_KEYS.contains(k)) || (capital && FUND_CAPITAL_KEYS.contains(k))) {
                    out.put(k, v);
                }
            });
        } else {
            fund.forEach((k, v) -> {
                if (!FUND_METRIC_KEYS.contains(k) && !FUND_CAPITAL_KEYS.contains(k)) out.put(k, v);
            });
        }
        return out;
    }

    /** A single dominant topic label for placement decisions (the key-value table gate). Metrics wins
     *  ties; the actual fact slice is the union (see {@link #fundSlice}). */
    private static String fundTopic(ReportSection section) {
        String t = bucketText(section);
        if (wantsMetrics(t)) return "METRICS";
        if (wantsCapital(t)) return "CAPITAL";
        return "OVERVIEW";
    }

    /** Metric keys that only exist when the fund has a recorded fair value (NAV/FMV-derived). Absent ALL
     *  of these, a NAV / net-asset / closing-balance section has genuinely nothing to state — DPI and
     *  committed capital are not a net asset value — so such a section must be suppressed rather than
     *  padded with tangential capital figures that invite the model to write filler around them. */
    private static final Set<String> VALUATION_BACKED_KEYS = Set.of(
            "Fair market value", "Valuation method",
            "TVPI (derived)", "RVPI (derived)",
            "Gross IRR", "Unrealized gross IRR",
            "Cost multiple", "Unrealized cost multiple",
            "Capital gain", "Unrealized capital gain");

    /** True when a section's core ask is a fund NAV / net-asset / closing-balance / current-valuation
     *  figure — which requires a recorded valuation the system may not have for this fund. */
    private static boolean demandsValuation(ReportSection section) {
        String t = ((section.title() == null ? "" : section.title()) + " "
                + (section.focus() == null ? "" : section.focus())).toLowerCase();
        return t.contains("nav") || t.contains("net asset") || t.contains("closing balance")
                || t.contains("closing capital") || t.contains("valuation") || t.contains("fair market")
                || t.contains("residual value") || t.contains("unrealized");
    }

    /** True when the section is a BROAD performance / returns section (not a narrow NAV-only ask). Such a
     *  section legitimately reports realised return metrics — DPI above all, which needs no fair value —
     *  so the valuation suppression must NOT strip it just because the title also says "valuation". */
    private static boolean isPerformanceSection(ReportSection section) {
        String t = ((section.title() == null ? "" : section.title()) + " "
                + (section.focus() == null ? "" : section.focus())).toLowerCase();
        return t.contains("performance") || t.contains("return") || t.contains("metric")
                || t.contains("multiple") || t.contains("dpi") || t.contains("tvpi")
                || t.contains("rvpi") || t.contains("irr") || t.contains("moic");
    }

    /** The fund fact slice a section may actually use — empty when the section is a PURELY valuation
     *  ask (NAV / net-asset / closing balance) the fund has no recorded fair value to back. A broader
     *  performance section keeps its slice even when no fair value exists, so realised metrics such as
     *  DPI still surface — and a capital-activity section likewise: its calls/distributions figures
     *  need no fair value, and a chatty focus mentioning "net asset movements" in passing must not
     *  suppress them. Keeps a pure NAV section from being padded with tangential capital figures. */
    private static Map<String, String> sectionFundSlice(ReportSection section, Map<String, String> fund) {
        Map<String, String> slice = fundSlice(section, fund);
        if (demandsValuation(section) && !isPerformanceSection(section)
                && !wantsCapital(bucketText(section))
                && slice.keySet().stream().noneMatch(VALUATION_BACKED_KEYS::contains)) {
            return Map.of();
        }
        return slice;
    }

    /** Honest placeholder for a data section the gather found nothing for — never a fabricated narrative. */
    private String notAvailable(List<String> subsections) {
        String msg = "This information was not available for the current reporting period.";
        if (subsections == null || subsections.isEmpty()) return msg;
        StringBuilder sb = new StringBuilder();
        for (String sub : subsections) {
            sb.append("## ").append(sub).append('\n').append(msg).append("\n\n");
        }
        return sb.toString().trim();
    }

    private static Map<String, String> filterKeys(Map<String, String> facts, String... keys) {
        if (facts == null) return Map.of();
        Map<String, String> out = new java.util.LinkedHashMap<>();
        for (String k : keys) {
            String v = facts.get(k);
            if (v != null) out.put(k, v);
        }
        return out;
    }

    private static String renderCompanies(List<Map<String, String>> companies) {
        if (companies == null || companies.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        int i = 1;
        for (Map<String, String> c : companies) {
            String name = c.getOrDefault("Company name", "Company " + i);
            sb.append(i++).append(". ").append(name).append('\n');
            c.forEach((k, v) -> {
                if (!"Company name".equals(k)) sb.append("   ").append(k).append(": ").append(v).append('\n');
            });
        }
        return sb.toString().trim();
    }

    /**
     * The subsections to drive a section's PROSE. PORTFOLIO sections (and COMPANY sections backed by the
     * fund's portfolio list rather than a single named company) render their figures as a table + charts,
     * so their prose is just a brief composition note — model-written subsections there only produce
     * empty or improvised ranking/geography prose. Suppressed for those agents; kept for all others.
     */
    private static List<String> proseSubsections(ReportSection section, ReportContext ctx) {
        String agent = section.agentName() == null ? "" : section.agentName().toUpperCase();
        List<String> subs = section.subsections() == null ? List.of() : section.subsections();
        if (agent.equals("PORTFOLIO")) return List.of();
        if (agent.equals("COMPANY")) {
            Map<String, String> company = ctx.gathered().snapshots().get(GatheredData.ROLE_COMPANY);
            boolean companyCentric = company != null && !company.isEmpty();
            if (!companyCentric) return List.of();   // fund-portfolio companies list → table carries detail
        }
        return subs;
    }

    /** Words that carry no topic on their own in a subsection title ("Available Return Metrics",
     *  "Key Lifecycle Dates" — key/available/metrics say nothing about WHICH facts back it). */
    private static final Set<String> SUBSECTION_FILLER = Set.of(
            "key", "main", "core", "the", "and", "for", "its", "available", "reported", "recent",
            "current", "overview", "summary", "status", "snapshot", "highlights", "details",
            "analysis", "breakdown", "data", "information", "metrics", "performance");

    /**
     * Keeps a model-proposed subsection only when the section's fact slice lexically backs its
     * topic: some content word of the title shares a 4-char prefix with a word of some fact LABEL
     * ("Capital Calls" ↔ "Total capital called"). The planner invents subsection titles freely
     * ("Key Lifecycle Dates" over a slice holding only capital totals) and the writer then captions
     * unrelated prose with them — an unsupported header is structure the data cannot honour.
     */
    private static List<String> supportedSubsections(List<String> subs, String facts) {
        if (subs == null || subs.isEmpty()) return List.of();
        Set<String> labelWords = new java.util.HashSet<>();
        for (String line : facts.split("\n")) {
            int colon = line.indexOf(':');
            if (colon <= 0) continue;
            for (String w : line.substring(0, colon).toLowerCase().split("[^a-z0-9]+")) {
                if (w.length() >= 3) labelWords.add(w);
            }
        }
        List<String> kept = new java.util.ArrayList<>();
        for (String sub : subs) {
            boolean supported = false;
            for (String w : sub.toLowerCase().split("[^a-z0-9]+")) {
                if (w.length() < 3 || SUBSECTION_FILLER.contains(w)) continue;
                for (String lw : labelWords) {
                    int n = Math.min(4, Math.min(w.length(), lw.length()));
                    if (w.regionMatches(0, lw, 0, n)) { supported = true; break; }
                }
                if (supported) break;
            }
            if (supported) kept.add(sub);
        }
        return kept;
    }

    /** A markdown heading line of any level; group 1 is the heading text. */
    private static final java.util.regex.Pattern HEADING_LINE =
            java.util.regex.Pattern.compile("^\\s*#{1,6}\\s*(.*)$");

    /**
     * Keeps a heading line only when it is one of the OUTLINE's subsection titles (normalized to ##).
     * The weak model echoes the section title as a heading (duplicating the h2 above it) and invents
     * headings of its own on sections the outline left heading-free — the document's structure must
     * stay the outline's, so every other heading line is dropped. Prose lines pass through untouched.
     */
    private static String sanitizeHeadings(String content, String sectionTitle, List<String> subsections) {
        if (content == null || content.isBlank()) return content;
        Set<String> allowed = new java.util.HashSet<>();
        if (subsections != null) subsections.forEach(s -> allowed.add(headingKey(s)));
        String titleKey = headingKey(sectionTitle);
        StringBuilder out = new StringBuilder();
        for (String line : content.split("\n", -1)) {
            Matcher m = HEADING_LINE.matcher(line);
            if (m.matches()) {
                String text = m.group(1).trim();
                // The writer prompt's format example "## SubsectionTitle" is sometimes taken
                // literally and glued onto the real title ("## SubsectionRecent Capital Calls") —
                // retry with the token stripped so the declared heading survives instead of being
                // dropped as unknown. An invented title stays dropped even after the strip.
                String rescued = text.replaceFirst("(?i)^subsection\\s*", "");
                if (allowed.contains(headingKey(text))) {
                    out.append("## ").append(text).append('\n');
                } else if (allowed.contains(headingKey(rescued))) {
                    out.append("## ").append(rescued).append('\n');
                }
            } else if (!titleKey.isEmpty() && headingKey(line.trim()).equals(titleKey)) {
                // The model also echoes the section title as a BARE prose line (no # prefix),
                // duplicating the h2 the document already renders above it — drop it.
            } else {
                out.append(line).append('\n');
            }
        }
        return out.toString().trim();
    }

    /** Normalized comparison key for heading text (case/punctuation-insensitive). */
    private static String headingKey(String s) {
        return s == null ? "" : s.toLowerCase().replaceAll("[^\\p{L}\\p{N}]+", " ").trim();
    }

    /** Grounded write: the model gets the section + its fact slice, and no tools. */
    private String callGrounded(ReportSection section, String facts, List<String> subsections) {
        StringBuilder user = new StringBuilder("Section: ").append(section.title()).append('\n');
        if (section.focus() != null && !section.focus().isBlank()) {
            user.append("Instructions: ").append(section.focus()).append('\n');
        }
        if (subsections != null && !subsections.isEmpty()) {
            user.append("Structure under these exact subsection headers (## prefix):\n");
            subsections.forEach(s -> user.append("## ").append(s).append('\n'));
        }
        user.append("\nFACTS (the ONLY information you may use):\n").append(facts).append('\n');
        try {
            return simpleChatClient.prompt()
                    .system(ReportingPrompt.GROUNDED_SECTION_SYSTEM_PROMPT)
                    .user(user.toString())
                    .call()
                    .content();
        } catch (Exception e) {
            log.warn("Grounded section '{}' model call failed: {}", section.title(), e.getMessage());
            return null;
        }
    }

    /** Headline facts the executive summary may use — kept tight so the summary stays a brief overview. */
    private static final Set<String> HEADLINE_KEYS = new java.util.LinkedHashSet<>(List.of(
            "Fund name", "Fund type", "Fund status", "Currency", "Vintage year",
            "Number of portfolio companies", "Companies invested", "Companies exited",
            "Committed capital", "Total capital called", "Total distributed",
            "DPI (derived)", "TVPI (derived)", "RVPI (derived)", "Gross IRR", "Cost multiple",
            "Fair market value"));

    /** A GENERAL section that is the report's executive summary / overview (not Outlook or Conclusion). */
    private static boolean isExecutiveSummary(ReportSection section) {
        String t = (section.title() == null ? "" : section.title()).toLowerCase();
        return t.contains("executive summary") || t.contains("summary") || t.equals("overview");
    }

    /** Identity facts a narrative section may safely reference — qualitative only, NO money/multiples,
     *  so the model can name the fund's real type/currency/vintage without restating figures. */
    private static final Set<String> IDENTITY_KEYS = new java.util.LinkedHashSet<>(List.of(
            "Fund name", "Fund type", "Fund status", "Currency", "Vintage year", "Region", "Jurisdiction",
            "Legal form", "Investor name", "Investor type", "Investor category", "Company name",
            "Sector", "Deal name", "Fund"));

    /** The report's primary entity snapshot (fund first, else company/deal/investor); null if none. */
    private static Map<String, String> primarySnapshot(ReportContext ctx) {
        Map<String, Map<String, String>> snaps = ctx.gathered().snapshots();
        for (String role : new String[]{GatheredData.ROLE_FUND, GatheredData.ROLE_COMPANY,
                GatheredData.ROLE_DEAL, GatheredData.ROLE_INVESTOR}) {
            Map<String, String> s = snaps.get(role);
            if (s != null && !s.isEmpty()) return s;
        }
        return null;
    }

    /** A compact digest of the report's real headline facts, drawn from the primary entity snapshot. */
    private String headlineDigest(ReportContext ctx) {
        Map<String, String> src = primarySnapshot(ctx);
        if (src == null) return "";
        Map<String, String> out = new java.util.LinkedHashMap<>();
        for (String k : HEADLINE_KEYS) {
            if (src.containsKey(k)) out.put(k, src.get(k));
        }
        if (out.isEmpty()) {                                  // non-fund entity → take a few of whatever exists
            src.entrySet().stream().limit(6).forEach(e -> out.put(e.getKey(), e.getValue()));
        }
        return renderFacts(out);
    }

    /** Qualitative identity facts (no figures) a narrative section may reference; empty when none. */
    private String identityDigest(ReportContext ctx) {
        Map<String, String> src = primarySnapshot(ctx);
        if (src == null) return "";
        Map<String, String> out = new java.util.LinkedHashMap<>();
        for (String k : IDENTITY_KEYS) {
            if (src.containsKey(k)) out.put(k, src.get(k));
        }
        return renderFacts(out);
    }

    /** A leaked catalog enumeration: a connective ("across", "including", …) followed by 3+ capitalised,
     *  comma-separated proper nouns — the shape the weak outline model uses when it copies the system-wide
     *  region/sector catalog into a focus. A single named place ("across France") is left untouched. */
    private static final java.util.regex.Pattern LEAKED_ENUMERATION = java.util.regex.Pattern.compile(
            "(?i)\\b(?:across|spanning|including|throughout|covering|in)\\s+"
                    + "\\p{Lu}[\\p{L}'’.\\-]*(?:\\s+\\p{Lu}[\\p{L}'’.\\-]*)*"        // first item (multi-word ok)
                    + "(?:\\s*,\\s*\\p{Lu}[\\p{L}'’.\\-]*(?:\\s+\\p{Lu}[\\p{L}'’.\\-]*)*){2,}"  // ≥2 more comma items
                    + "(?:\\s*,?\\s+and\\s+\\p{Lu}[\\p{L}'’.\\-]*(?:\\s+\\p{Lu}[\\p{L}'’.\\-]*)*)?");

    /** Strips, from a section's focus: leaked catalog enumerations (e.g. "across France, Algeria, …"
     *  that the model copied from the entity catalog), parenthetical examples ("(e.g., Healthcare)"),
     *  and bare figures — so a write is never led into restating numbers or inventing a geography/sector
     *  the entity does not have. */
    private static ReportSection withStrippedFocus(ReportSection section) {
        String focus = section.focus() == null ? null
                : LEAKED_ENUMERATION.matcher(section.focus()).replaceAll(" ")  // drop copied catalog lists
                    .replaceAll("\\([^)]*\\)", " ")              // drop parenthetical examples
                    .replaceAll("\\b\\d[\\d.,]*\\b", " ")        // drop bare figures
                    .replaceAll("\\s+([,.])", "$1")             // tidy space left before punctuation
                    .replaceAll("\\s{2,}", " ").trim();
        return new ReportSection(section.title(), section.agentName(), focus, section.subsections());
    }

    /** Narrative-only write for sections with no gathered data (GENERAL intro/outlook/conclusion). */
    private String callNarrative(ReportSection section, String reportTitle, List<String> subsections,
                                 String identityContext) {
        StringBuilder user = new StringBuilder();
        if (reportTitle != null && !reportTitle.isBlank()) {
            user.append("REPORT SUBJECT: ").append(reportTitle).append("\n\n");
        }
        user.append("Write the content for this report section.\n\nSection: ")
                .append(section.title()).append('\n');
        if (section.focus() != null && !section.focus().isBlank()) {
            user.append("Instructions: ").append(section.focus()).append('\n');
        }
        if (subsections != null && !subsections.isEmpty()) {
            user.append("Structure under these exact subsection headers (## prefix):\n");
            subsections.forEach(s -> user.append("## ").append(s).append('\n'));
        }
        if (identityContext != null && !identityContext.isBlank()) {
            user.append("\nVERIFIED ENTITY FACTS — you may reference these qualitative facts, but do NOT "
                    + "introduce any sector, strategy, geography, company, or figure that is not listed here:\n")
                    .append(identityContext).append('\n');
        }
        user.append("""

ABSOLUTE RULES — you have no data for this section beyond the VERIFIED ENTITY FACTS above:
- Do NOT fabricate numbers, dates, names, achievements, or specific outcomes.
- Do NOT assert a sector focus, strategy, or geography unless it appears in the VERIFIED ENTITY FACTS.
- Write only broad, professional framing (report structure, general investment mandate context).""");
        try {
            return simpleChatClient.prompt()
                    .system(ReportingPrompt.GENERAL_SECTION_SYSTEM_PROMPT)
                    .user(user.toString())
                    .call()
                    .content();
        } catch (Exception e) {
            log.warn("Narrative section '{}' model call failed: {}", section.title(), e.getMessage());
            return null;
        }
    }

    /** Spelled-out numbers (small words, teens, tens, scale words). A grounded section must restate the
     *  facts' digits verbatim — when the weak model spells a number instead (e.g. "thirty-six" for 36,
     *  "ten" for 10, "five" for 5) it slips past the digit check, so we reject it and fall back to digit
     *  rendering. "one" is deliberately excluded: as a word ("one of", "no one") it is far too common in
     *  legitimate prose, and the digit guard already catches a fabricated numeral 1. */
    private static final java.util.regex.Pattern SPELLED_NUMBER = java.util.regex.Pattern.compile(
            "(?i)\\b(two|three|four|five|six|seven|eight|nine|"
                    + "ten|eleven|twelve|thirteen|fourteen|fifteen|sixteen|seventeen|eighteen|nineteen|"
                    + "twenty|thirty|forty|fifty|sixty|seventy|eighty|ninety|hundred|thousand|million|billion)\\b");

    /** One numeric token: a digit run that may carry internal thousands/decimal separators (90, 0.12,
     *  1,360,000, 4.50). Trailing separators are trimmed by {@link #numberTokens}. */
    private static final java.util.regex.Pattern NUMBER_TOKEN =
            java.util.regex.Pattern.compile("\\d[\\d.,]*");

    /** Single-word spelled numbers → digits. Used to RESCUE legitimate prose: when the model spells a
     *  number whose digit form is in the facts (e.g. "twelve" while the facts say 12) we convert it and
     *  keep the prose, instead of discarding it. "one" is excluded on purpose — as a word it is far too
     *  common ("one of", "no one") to safely turn into a digit. Compound forms ("thirty-six") and scale
     *  words ("million") are intentionally absent, so they still route to deterministic rendering. */
    private static final Map<String, String> SPELLED_TO_DIGIT = Map.ofEntries(
            Map.entry("two", "2"), Map.entry("three", "3"), Map.entry("four", "4"), Map.entry("five", "5"),
            Map.entry("six", "6"), Map.entry("seven", "7"), Map.entry("eight", "8"), Map.entry("nine", "9"),
            Map.entry("ten", "10"), Map.entry("eleven", "11"), Map.entry("twelve", "12"),
            Map.entry("thirteen", "13"), Map.entry("fourteen", "14"), Map.entry("fifteen", "15"),
            Map.entry("sixteen", "16"), Map.entry("seventeen", "17"), Map.entry("eighteen", "18"),
            Map.entry("nineteen", "19"), Map.entry("twenty", "20"), Map.entry("thirty", "30"),
            Map.entry("forty", "40"), Map.entry("fifty", "50"), Map.entry("sixty", "60"),
            Map.entry("seventy", "70"), Map.entry("eighty", "80"), Map.entry("ninety", "90"));

    /** Replaces each standalone spelled number with its digit form (whole-word, case-insensitive). */
    private static String normalizeSpelledNumbers(String text) {
        if (text == null) return null;
        String out = text;
        for (Map.Entry<String, String> e : SPELLED_TO_DIGIT.entrySet()) {
            out = out.replaceAll("(?i)\\b" + e.getKey() + "\\b", e.getValue());
        }
        return out;
    }

    /** A strong causal/attribution connector with a figure on BOTH sides of it in one sentence. The
     *  facts are independent label:value pairs — they never state that one figure produced another —
     *  so prose like "5 drawdown notices issued to 10 companies" or "distributions of TND 10M
     *  resulting in a DPI of 0.12x" is a relationship the model invented, even though every number
     *  is individually grounded. Digits are required on both flanks so ordinary uses ("notices
     *  issued to investors") pass; the numeric guard cannot see this failure at all. */
    private static final java.util.regex.Pattern FABRICATED_LINK = java.util.regex.Pattern.compile(
            "(?i)\\d[^.;!?]*\\b(?:result(?:ing|ed)\\s+in|issued\\s+to|driven\\s+by|leading\\s+to|"
                    + "led\\s+to|translat(?:ing|ed)\\s+(?:in)?to|yield(?:ing|ed)|"
                    // Same invented-relationship class, observed live: "0.12x based on a Total
                    // invested figure of TND 100K … involving Companies invested totaling 10" —
                    // asserts a computation basis the facts never state. Rule 8 of the writer
                    // prompt names involving/due to; the regex must enforce what the rule forbids.
                    + "based\\s+on|involving|due\\s+to)\\b[^.;!?]*\\d");

    /**
     * The prose to keep IF its numbers are trustworthy, else null. Spelled-out numbers are first
     * converted to digits so legitimate prose ("twelve" when the facts say 12) survives as "12";
     * the converted text is then number-checked, and prose that wires two grounded figures together
     * with an invented cause/effect link is rejected outright. A null result means the caller must
     * fall back to deterministic rendering. Returning the NORMALIZED text guarantees digits.
     */
    private static String groundedOrNull(String content, String facts) {
        if (content == null || content.isBlank()) return null;
        String normalized = normalizeSpelledNumbers(content);
        if (hasFabricatedLink(normalized, facts)) return null;
        if (namesAbsentMetric(normalized, facts)) return null;
        if (namesAbsentGovernanceBody(normalized, facts)) return null;
        return groundedNumbers(normalized, facts) ? normalized : null;
    }

    /** Fixed PE metric acronyms; prose may name one ONLY when the FACTS carry it. The numeric guard
     *  cannot see a RELABELING ("FMV is recorded as TND 100K" pasted from a Total-invested fact, or
     *  "DPI based on NAV data" for a fund with no NAV) because every digit is individually grounded —
     *  the metric NAME itself is the fabrication, so it gets the same rejection path. */
    private static final java.util.regex.Pattern METRIC_TOKEN =
            java.util.regex.Pattern.compile("(?i)\\b(IRR|TVPI|RVPI|MOIC|NAV|FMV)\\b");

    private static boolean namesAbsentMetric(String normalized, String facts) {
        String factsLower = facts == null ? "" : facts.toLowerCase();
        Matcher m = METRIC_TOKEN.matcher(normalized);
        while (m.find()) {
            if (!factsLower.contains(m.group(1).toLowerCase())) return true;
        }
        return false;
    }

    /** Fixed PE governance body types — the committee-domain analogue of {@link #METRIC_TOKEN}.
     *  A meeting fact carries its type verbatim (e.g. "COD"), so when the prose asserts a typed body
     *  the facts never name ("IPAE held 1 Investment and Audit committee meeting" over a COD fact),
     *  the type itself is the fabrication — usually pasted from a planner focus that invented it.
     *  Bare "committee"/"meeting" stays legal; only a TYPED body is checked against the facts. */
    private static final java.util.regex.Pattern GOVERNANCE_BODY = java.util.regex.Pattern.compile(
            "(?i)\\b((?:investment|audit|remuneration|advisory|supervisory|steering)"
                    + "(?:\\s+and\\s+(?:investment|audit|remuneration|advisory|supervisory|steering))?"
                    + "\\s+committees?|board\\s+of\\s+directors)\\b");

    private static boolean namesAbsentGovernanceBody(String normalized, String facts) {
        String factsLower = facts == null ? "" : facts.toLowerCase();
        Matcher m = GOVERNANCE_BODY.matcher(normalized);
        while (m.find()) {
            String body = m.group(1).toLowerCase().replaceAll("\\s+", " ").replaceFirst("committees$", "committee");
            if (!factsLower.contains(body)) return true;
        }
        return false;
    }

    /** True when prose wires two figures with a causal connector the FACTS do not state. One
     *  exception: a connector INTO a metric the facts label as derived ("Total distributed reached
     *  TND 10M, resulting in a DPI (derived) of 0.12x") states a relationship the fact label ITSELF
     *  declares — the figure is computed from the others. The weak model reaches for this natural
     *  construction almost every run, and rejecting it repeatedly cost the executive summary its
     *  prose. Every other flank pairing still rejects. */
    private static boolean hasFabricatedLink(String normalized, String facts) {
        boolean factsDeclareDerived = facts != null && facts.toLowerCase().contains("derived");
        Matcher m = FABRICATED_LINK.matcher(normalized);
        while (m.find()) {
            if (factsDeclareDerived && m.group().toLowerCase().contains("derived")) continue;
            return true;
        }
        return false;
    }

    /** The set of distinct numeric tokens in a string (trailing punctuation trimmed). Used for exact
     *  membership so a fabricated "20" is NOT accepted just because "2026" contains the substring. */
    private static Set<String> numberTokens(String s) {
        Set<String> out = new java.util.HashSet<>();
        if (s == null) return out;
        Matcher m = NUMBER_TOKEN.matcher(s);
        while (m.find()) {
            String t = m.group().replaceAll("[.,]+$", "");
            if (!t.isEmpty()) out.add(t);
        }
        return out;
    }

    /**
     * True when the prose's numbers are trustworthy: EVERY numeric token in the prose (including single
     * digits) exactly matches a numeric token present in the facts, AND no number is spelled out in
     * words. Membership is by whole-token equality — not substring — so the model cannot smuggle a "20"
     * out of a "2026" or invent a count the facts never state. A false result routes the section to the
     * deterministic digit rendering ({@link #factsFallback}), blocking invented, reworded, and
     * spelled-out figures alike.
     */
    private static boolean groundedNumbers(String text, String facts) {
        if (text == null) return false;
        if (SPELLED_NUMBER.matcher(text).find()) return false;
        Set<String> allowed = numberTokens(facts);
        Matcher m = NUMBER_TOKEN.matcher(text);
        while (m.find()) {
            String t = m.group().replaceAll("[.,]+$", "");
            if (!t.isEmpty() && !allowed.contains(t)) return false;
        }
        return true;
    }

    /** The weak model sometimes pastes a fact line verbatim inside a sentence ("a total of
     *  Number of capital movements: 36 during the period"), label and all. The labels are known —
     *  they are the fact lines' keys — so each echoed "Label: value" is deterministically reduced
     *  to its value. Only the exact pairing is touched; a label or value alone is legitimate prose. */
    private static String stripEchoedLabels(String content, String facts) {
        if (content == null || facts == null) return content;
        String out = content;
        for (String line : facts.split("\n")) {
            int colon = line.indexOf(": ");
            if (colon <= 0) continue;
            String label = line.substring(0, colon).trim();
            String value = line.substring(colon + 2).trim();
            if (label.isEmpty() || value.isEmpty()) continue;
            // CASE DISCIPLINE: a PASTED fact line keeps the fact's exact capitalization ("Number of
            // capital movements: 36" mid-sentence), while natural prose lowercases the same words
            // ("13 portfolio companies: Biophonia, …" is a legitimate list intro, and "the number of
            // portfolio companies stands at 13" is grammatical). So the colon and filler forms match
            // case-SENSITIVELY — only the value-BEFORE-label echo ("13 number of portfolio
            // companies"), unnatural in any case, is matched case-insensitively.
            if (label.regionMatches(true, 0, "Number of ", 0, 10)) {
                // Counter facts keep their noun: "a total of Number of capital movements: 36"
                // reads as "a total of 36 capital movements", not a dangling "a total of 36".
                String noun = label.substring(10);
                out = out.replace(label + ": " + value, value + " " + noun);
                out = replaceIgnoreCase(out, value + " " + label, value + " " + noun);
                // Filler-verb echo ("the Number of drawdown notices issued equal to 5" → "5 drawdown
                // notices"): up to 4 plain words between the pasted label and its value; a leading
                // article is consumed so "there were a 5 drawdown notices" can't be produced.
                out = java.util.regex.Pattern
                        .compile("(?:\\b(?:a|an|the)\\s+)?" + java.util.regex.Pattern.quote(label)
                                + "\\s+(?:\\w+\\s+){0,4}?" + java.util.regex.Pattern.quote(value) + "\\b")
                        .matcher(out)
                        .replaceAll(java.util.regex.Matcher.quoteReplacement(value + " " + noun));
            } else {
                out = out.replace(label + ": " + value, value);
            }
        }
        return out;
    }

    /** Literal replace, case-insensitive — the model lowercases echoed labels mid-sentence
     *  ("out of 13 number of portfolio companies"), which a case-sensitive replace misses. */
    private static String replaceIgnoreCase(String text, String target, String replacement) {
        return java.util.regex.Pattern
                .compile(java.util.regex.Pattern.quote(target), java.util.regex.Pattern.CASE_INSENSITIVE)
                .matcher(text)
                .replaceAll(java.util.regex.Matcher.quoteReplacement(replacement));
    }

    /** Attempts per grounded section call. A rejection is usually one stray connector or figure in
     *  an otherwise-fine draft ("…TND 10M, yielding a DPI of 0.12x"), and a fresh sample from the
     *  stochastic model typically passes — one retry keeps prose in sections the fallback would
     *  otherwise render as a bare facts list. Same resilience pattern as the outline retry loop. */
    private static final int GROUNDED_MAX_ATTEMPTS = 2;

    /** The section's grounded prose after up to {@link #GROUNDED_MAX_ATTEMPTS} samples, or null when
     *  every attempt tripped the grounding guard and the caller must fall back deterministically. */
    private String groundedAttempts(ReportSection section, String facts, List<String> subs) {
        for (int attempt = 1; attempt <= GROUNDED_MAX_ATTEMPTS; attempt++) {
            String grounded = groundedOrNull(callGrounded(withStrippedFocus(section), facts, subs), facts);
            if (grounded != null) return grounded;
        }
        return null;
    }

    /** Model prose that narrates data being missing, in the weak model's observed disguises. Kept
     *  narrower than the outline-side pattern: prose legitimately says "without constraints" or
     *  "despite limitations of scale", so only data-ish limitation talk is matched here. */
    private static final java.util.regex.Pattern UNAVAILABILITY_SENTENCE = java.util.regex.Pattern.compile(
            "(?i)\\b(unavailab\\w*|un(?:recorded|reported|tracked|disclosed)|"
                    + "(?:does|do)\\s+not\\s+(?:provide|contain|include|record|track)|"
                    + "not\\s+(?:currently\\s+|yet\\s+)?(?:available|recorded|reported|found|tracked|provided|disclosed|documented)|"
                    + "no\\s+(?:\\w+\\s+){0,3}(?:data|records?|metrics?|figures?)|missing|lack\\s+of|absence\\s+of|"
                    // Frame form: "No gross/net IRR, TVPI, or capital gain figures are available" —
                    // the word-count form above can't span slashes and comma lists. Broader nouns than
                    // the word-count form: "No other decisions or outcomes are documented" is the same
                    // gap-narration, but decisions/outcomes alone are too common for the loose form.
                    + "no\\b[^.;!?]{0,80}\\b(?:data|records?|metrics?|figures?|decisions?|outcomes?)\\s+(?:is|are|were|was)\\s+(?:available|provided|recorded|reported|documented)|"
                    + "cannot\\s+be\\s+(?:calculat|comput|deriv|determin)\\w*|"
                    + "(?:valuation|data|information|reporting|metrics?)\\s+(?:gaps?|limitation\\w*))\\b");

    /** Model prose ABOUT the document instead of the subject — title echoes ("The Outlook section
     *  of this report establishes…"), cross-references ("Stakeholders are encouraged to consult the
     *  detailed financial analysis sections"), and remarks about what this section does or doesn't
     *  present. A report never narrates itself; these sentences are pure filler. */
    private static final java.util.regex.Pattern META_TALK = java.util.regex.Pattern.compile(
            "(?i)\\b(this\\s+(?:narrative\\s+)?(?:section|report|document)|"
                    + "the\\s+(?:system|database|dataset)\\b|the\\s+available\\s+(?:data|records?)\\b|"
                    + "(?:stakeholders|readers|investors|users)\\s+(?:are\\s+)?(?:encouraged|advised|invited|directed|urged)|"
                    + "consult\\s+the|refer\\s+to\\s+the|"
                    + "at\\s+this\\s+stage\\s+of\\s+(?:the\\s+)?report\\w*|"
                    + "(?:presented|detailed|addressed|covered)\\s+in\\s+(?:the|this)\\s+\\w+\\s+section)\\b");

    /** Drops model-written sentences the report must not contain: missing-data narration
     *  ("Performance data is not available for this period.") and self-referential meta-talk.
     *  Honest gap statements belong to the deterministic notAvailable / factsFallback paths, which
     *  never pass through here — model prose must present facts about the SUBJECT only. A section
     *  whose prose was ONLY disallowed sentences empties out and degrades to notAvailable. */
    /** A narrative sentence asserting a concrete operational EVENT the writer has no data for —
     *  "Upcoming capital calls are scheduled to…", "exit activities are progressing through their
     *  respective closing processes", "Several key portfolio entities currently undergo active due
     *  diligence". No figures, so the numeric guard can't see it, but each is a factual claim about
     *  pending/scheduled events invented off a baited focus. Narrative-path only (see call site). */
    private static final java.util.regex.Pattern UNFOUNDED_EVENT_CLAIM = java.util.regex.Pattern.compile(
            "(?i)\\b(?:(?:upcoming|anticipated|expected|planned|scheduled|pending)\\s+"
                    + "(?:capital\\s+calls?|exits?|exit\\s+\\w+|distributions?|transactions?|closings?|"
                    + "divestments?|acquisitions?|due\\s+diligence|restructurings?)|"
                    + "(?:are|is|remains?)\\s+(?:currently\\s+)?(?:scheduled|underway|progressing|in\\s+progress|pending)|"
                    + "currently\\s+undergo\\w*|"
                    + "transaction\\s+dates?|"
                    + "due\\s+diligence\\s+(?:procedures?|reviews?|processes?|assessments?))\\b");

    /** Drops narrative sentences that assert unfounded scheduled/pending/ongoing events. Heading
     *  lines pass through; a fully-emptied narrative degrades downstream like any scrubbed prose. */
    private static String stripUnfoundedEventClaims(String content) {
        if (content == null || content.isBlank()) return content;
        StringBuilder out = new StringBuilder();
        for (String line : content.split("\n", -1)) {
            if (out.length() > 0) out.append('\n');
            if (line.startsWith("#")) { out.append(line); continue; }
            StringBuilder kept = new StringBuilder();
            for (String sentence : line.split("(?<=[.!?])\\s+")) {
                if (UNFOUNDED_EVENT_CLAIM.matcher(sentence).find()) continue;
                if (kept.length() > 0) kept.append(' ');
                kept.append(sentence);
            }
            out.append(kept);
        }
        return out.toString().trim();
    }

    /** A TeX inline-math wrapper the model sometimes puts around figures ("$TND\ 90M$", "$13$",
     *  "$0.12x$") — the delimiters render literally in the report. Only space-free content (or
     *  content whose spaces are TeX-escaped "\ ") is unwrapped, so a legitimate pair of dollar
     *  amounts in prose ("$5M and $6M") is never treated as a math span. */
    private static final java.util.regex.Pattern TEX_MATH_SPAN =
            java.util.regex.Pattern.compile("\\$((?:\\\\.|[^$\\s\\\\])+)\\$");

    private static String stripMathMarkup(String content) {
        return TEX_MATH_SPAN.matcher(content).replaceAll("$1").replace("\\ ", " ");
    }

    private static String stripDisallowedSentences(String content) {
        if (content == null || content.isBlank()) return content;
        content = stripMathMarkup(content);   // both model paths (grounded + narrative) pass through here
        StringBuilder out = new StringBuilder();
        for (String line : content.split("\n", -1)) {
            if (out.length() > 0) out.append('\n');
            if (line.startsWith("#")) { out.append(line); continue; }
            StringBuilder kept = new StringBuilder();
            for (String sentence : line.split("(?<=[.!?])\\s+")) {
                if (UNAVAILABILITY_SENTENCE.matcher(sentence).find()) continue;
                if (META_TALK.matcher(sentence).find()) continue;
                if (kept.length() > 0) kept.append(' ');
                kept.append(sentence);
            }
            out.append(kept);
        }
        return out.toString().trim();
    }

    /** Deterministic, fully-grounded rendering used when the model's prose can't be trusted. */
    private String factsFallback(List<String> subsections, String facts) {
        StringBuilder sb = new StringBuilder();
        if (subsections != null && !subsections.isEmpty()) {
            sb.append("## ").append(subsections.get(0)).append('\n');
        }
        for (String line : facts.split("\n")) {
            String t = line.trim();
            if (!t.isEmpty()) sb.append(t).append('\n');
        }
        return sb.toString().trim();
    }

    /** Per-report grounding context, gathered once and shared across all sections. */
    private record ReportContext(ExtractedEntities extracted, GatheredData gathered,
                                 List<Map<String, String>> portfolioCompanies, Set<String> usedDatasets,
                                 Set<String> renderedSlices) {}

    /** Removes sections that collapsed to nothing — a data section whose fact slice was already
     *  rendered earlier (see the de-duplication guard in {@link #generateSectionContent}) carries
     *  neither prose nor extras, so it must not leave an empty heading or a dangling TOC entry. */
    private static List<SectionContent> dropEmptySections(List<SectionContent> sections) {
        return sections.stream()
                .filter(sc -> (sc.content() != null && !sc.content().isBlank())
                        || (sc.extrasHtml() != null && !sc.extrasHtml().isBlank()))
                .collect(Collectors.toList());
    }

    private String buildHtmlDocument(String title, List<SectionContent> sections, TemplateStyleConfig template) {
        StringBuilder html = new StringBuilder();

        html.append("<!DOCTYPE html>\n");
        html.append("<html lang=\"en\">\n");
        html.append("<head>\n");
        html.append("  <meta charset=\"UTF-8\">\n");
        html.append("  <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n");
        html.append("  <title>").append(title).append("</title>\n");
        html.append(buildStyles(template));
        html.append("</head>\n");
        html.append("<body>\n");

        html.append("  <div class=\"report-header\">\n");
        html.append("    <h1>").append(title).append("</h1>\n");
        html.append("    <p class=\"report-date\">").append(java.time.LocalDate.now()).append("</p>\n");
        html.append("  </div>\n");

        html.append("  <div class=\"toc\">\n");
        html.append("    <h2>Table of Contents</h2>\n");
        html.append("    <ul>\n");
        for (int i = 0; i < sections.size(); i++) {
            html.append("      <li><a href=\"#section").append(i).append("\">")
                .append(sections.get(i).title()).append("</a></li>\n");
        }
        html.append("    </ul>\n");
        html.append("  </div>\n");

        for (int i = 0; i < sections.size(); i++) {
            SectionContent section = sections.get(i);
            html.append("  <div class=\"section\" id=\"section").append(i).append("\">\n");
            html.append("    <h2>").append(escapeHtml(section.title())).append("</h2>\n");
            html.append("    <div class=\"section-content\">\n");
            String cleanedContent = cleanMarkdown(section.content());
            html.append(formatIntoHtmlParagraphs(cleanedContent));
            if (section.extrasHtml() != null && !section.extrasHtml().isBlank()) {
                html.append(section.extrasHtml());
            }
            html.append("    </div>\n");
            html.append("  </div>\n");
        }

        html.append("</body>\n");
        html.append("</html>\n");

        return html.toString();
    }

    private String buildStyles(TemplateStyleConfig template) {
        StringBuilder css = new StringBuilder();

        String headerTextColor = isLightColor(template.getPrimaryColor()) ? "#111111" : "#FFFFFF";
        String h2Color = isLightColor(template.getPrimaryColor())
                         ? template.getAccentColor()
                         : template.getPrimaryColor();

        css.append("<style>\n");
        css.append("* { margin: 0; padding: 0; box-sizing: border-box; }\n");
        css.append("body {\n");
        css.append("  font-family: ").append(template.getBodyFont()).append(";\n");
        css.append("  color: ").append(template.getTextColor()).append(";\n");
        css.append("  background-color: ").append(template.getBackgroundColor()).append(";\n");
        css.append("  font-size: 14px;\n");
        css.append("  line-height: 1.7;\n");
        css.append("}\n");

        css.append(".report-header {\n");
        css.append("  background: linear-gradient(135deg, ").append(template.getPrimaryColor()).append(" 0%, ");
        css.append(template.getAccentColor()).append(" 100%);\n");
        css.append("  color: ").append(headerTextColor).append(";\n");
        css.append("  padding: 50px 40px;\n");
        css.append("  text-align: center;\n");
        css.append("}\n");

        css.append(".report-header h1 {\n");
        css.append("  font-family: ").append(template.getHeadingFont()).append(";\n");
        css.append("  color: ").append(headerTextColor).append(" !important;\n");
        css.append("  font-size: 34px;\n");
        css.append("  font-weight: bold;\n");
        css.append("  margin: 0;\n");
        css.append("}\n");

        css.append(".report-date {\n");
        css.append("  color: ").append(headerTextColor).append(";\n");
        css.append("  font-size: 13px;\n");
        css.append("  margin-top: 10px;\n");
        css.append("}\n");

        css.append(".toc {\n");
        css.append("  border: 1px solid ").append(template.getAccentColor()).append(";\n");
        css.append("  border-left: 6px solid ").append(template.getAccentColor()).append(";\n");
        css.append("  padding: 24px 36px;\n");
        css.append("  margin: 30px 40px;\n");
        css.append("}\n");

        css.append(".toc h2 {\n");
        css.append("  border: none;\n");
        css.append("  padding-left: 0;\n");
        css.append("  color: ").append(h2Color).append(";\n");
        css.append("}\n");

        css.append(".toc a {\n");
        css.append("  color: ").append(template.getAccentColor()).append(";\n");
        css.append("  text-decoration: none;\n");
        css.append("}\n");

        css.append("h2 {\n");
        css.append("  font-family: ").append(template.getHeadingFont()).append(";\n");
        css.append("  color: ").append(h2Color).append(";\n");
        css.append("  font-size: 20px;\n");
        css.append("  border-left: 5px solid ").append(template.getAccentColor()).append(";\n");
        css.append("  padding-left: 14px;\n");
        css.append("  margin: 28px 0 12px 0;\n");
        css.append("}\n");

        css.append(".section {\n");
        css.append("  padding: 40px;\n");
        css.append("  border-top: 2px solid ").append(template.getAccentColor()).append(";\n");
        css.append("}\n");

        css.append(".section-content p {\n");
        css.append("  margin-bottom: 13px;\n");
        css.append("  color: ").append(template.getTextColor()).append(";\n");
        css.append("}\n");

        css.append(".section-content h3 {\n");
        css.append("  font-family: ").append(template.getHeadingFont()).append(";\n");
        css.append("  color: ").append(h2Color).append(";\n");
        css.append("  font-size: 16px;\n");
        css.append("  font-weight: 600;\n");
        css.append("  margin: 20px 0 8px 0;\n");
        css.append("}\n");

        css.append(".section-content h4 {\n");
        css.append("  font-family: ").append(template.getHeadingFont()).append(";\n");
        css.append("  color: ").append(template.getTextColor()).append(";\n");
        css.append("  font-size: 14px;\n");
        css.append("  font-weight: 600;\n");
        css.append("  margin: 16px 0 6px 0;\n");
        css.append("}\n");

        css.append("</style>\n");
        return css.toString();
    }

    private boolean isLightColor(String hexColor) {
        if (hexColor == null || hexColor.length() < 7) return false;
        try {
            String hex = hexColor.replace("#", "");
            int r = Integer.parseInt(hex.substring(0, 2), 16);
            int g = Integer.parseInt(hex.substring(2, 4), 16);
            int b = Integer.parseInt(hex.substring(4, 6), 16);
            double luminance = (0.299 * r + 0.587 * g + 0.114 * b) / 255;
            return luminance > 0.5;
        } catch (Exception e) {
            return false;
        }
    }

    private String escapeHtml(String text) {
        if (text == null) return "";
        return text
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;");
    }

    private String cleanMarkdown(String content) {
        if (content == null) return "";

        // Strip inline ID references
        String cleaned = content.replaceAll("(?i)\\((?:fund|investor|company|deal|contact|entity)?\\s*id[:\\s]+\\d+\\)", "");
        cleaned = cleaned.replaceAll("(?i)(?<![a-zA-Z-])(?:fund|investor|company|deal|contact|entity|notice|event|record|object)\\s+id\\s*[:#]?\\s*\\d+", "");
        cleaned = cleaned.replaceAll("(?i),?\\s*identified by\\s+(?:fund\\s+)?id\\s+\\d+\\s*,?", "");
        cleaned = cleaned.replaceAll("(?i)(?:,?\\s*)?(?:with a )?unique identifier(?:\\s+of)?\\s+\\d+", "");
        cleaned = cleaned.replaceAll("(?i)(?:,?\\s*)?for\\s+id\\s+\\d+", "");
        cleaned = cleaned.replaceAll("(?i),?\\s*identified by country(?:\\s+code)?\\s+\\d+", "");
        // Fix dangling "identified by ,": the entity-id regex strips "fund id 7" before the "identified by" regex can consume the whole phrase
        cleaned = cleaned.replaceAll("(?i),\\s*identified by[^,a-zA-Z]*,", "");
        cleaned = cleaned.replaceAll("(?i),?\\s*(?:which\\s+)?appears?\\s+as\\s+a\\s+(?:\\w+\\s+)*formatting\\s+artifact[^.]*", "");
        cleaned = cleaned.replaceAll("\\bCAPITAL_CALL\\b", "capital call");
        cleaned = cleaned.replaceAll("\\bDRAWDOWN\\b", "drawdown");
        // Strip "identified as ID N" pattern (e.g. "event identified as ID 35")
        cleaned = cleaned.replaceAll("(?i),?\\s*identified as ID\\s+\\d+", "");
        cleaned = cleaned.replaceAll("\\bfirstInvestmentDate\\b", "first investment date");
        cleaned = cleaned.replaceAll("\\bzero\\.0\\b", "zero");
        // Strip epoch timestamps in parentheses (with or without "Timestamp:" / "timestamp " label)
        cleaned = cleaned.replaceAll("(?i)\\s*\\(timestamp[:\\s]+1\\d{12}\\)", "");
        cleaned = cleaned.replaceAll("\\s*\\(1\\d{12}\\)", "");
        // Strip scientific notation on standalone numbers (e.g. 2.0E7 → nothing, already shown nearby)
        cleaned = cleaned.replaceAll("\\s*\\(\\d+\\.\\d+E\\d+\\)", "");
        // Strip bold/italic
        cleaned = cleaned.replaceAll("\\*\\*(.+?)\\*\\*", "$1");
        cleaned = cleaned.replaceAll("__(.+?)__", "$1");
        cleaned = cleaned.replaceAll("\\*(.+?)\\*", "$1");
        cleaned = cleaned.replaceAll("_(.+?)_", "$1");
        // Strip h1 (#) entirely; promote ### to ## so subsection titles survive as headings; strip h4+
        cleaned = cleaned.replaceAll("(?m)^#(?!#)[^\\n]*\\n?", "");
        cleaned = cleaned.replaceAll("(?m)^###\\s+", "## ");
        cleaned = cleaned.replaceAll("(?m)^#{4,}\\s+", "");
        // Strip code
        cleaned = cleaned.replaceAll("`(.+?)`", "$1");
        cleaned = cleaned.replaceAll("```[\\s\\S]*?```", "");
        // Strip links
        cleaned = cleaned.replaceAll("\\[(.+?)\\]\\(.+?\\)", "$1");
        // Strip bullet markers
        cleaned = cleaned.replaceAll("(?m)^\\s*[-*+]\\s+", "");
        // Strip numbered list markers (1. , 2. , etc.)
        cleaned = cleaned.replaceAll("(?m)^\\s*\\d+\\.\\s+", "");
        // Strip horizontal rule separators
        cleaned = cleaned.replaceAll("(?m)^-{3,}\\s*$", "");
        // Strip chatbot preamble openers (entire sentence up to first period)
        cleaned = cleaned.replaceAll("(?mi)^Based on (the |this )?(JSON data|data|available data|available information) (?:provided|available|retrieved|you provided)[^\\n]*?\\n", "");
        cleaned = cleaned.replaceAll("(?mi)^Based on the available (data|information)[^\\n]*$", "");
        cleaned = cleaned.replaceAll("(?mi)^This data represents\\b[^\\n]*\\.\\s*", "");
        cleaned = cleaned.replaceAll("(?mi)^(Here's|Here is) (a |an )?(summary|breakdown|overview|analysis|detailed breakdown|detailed analysis|structured summary)( of\\b[^\\n]*)?[.:]?\\s*", "");
        cleaned = cleaned.replaceAll("(?mi)^Below is (a |an |the )[^\\n]*[.:]\\s*", "");
        // Strip chatbot closing / meta-commentary phrases
        cleaned = cleaned.replaceAll("(?mi)^Would you like (me to|to)\\b[^\\n]*$", "");
        cleaned = cleaned.replaceAll("(?mi)^(Do you want|Should I|Let me know)\\b[^\\n]*$", "");
        cleaned = cleaned.replaceAll("(?mi)^This appears to be\\b[^\\n]*$", "");
        cleaned = cleaned.replaceAll("(?mi)^Note:\\s*[^\\n]*$", "");
        cleaned = cleaned.replaceAll("(?mi)^Key Observation[s]?[^\\n]*$", "");
        // Strip model error/apology phrases that bleed through on tool failures
        cleaned = cleaned.replaceAll("(?mi)^I apologize\\b[^\\n]*$", "");
        cleaned = cleaned.replaceAll("(?mi)^I (cannot|can't|am unable to)\\b[^\\n]*$", "");
        cleaned = cleaned.replaceAll("(?mi)^Please provide\\b[^\\n]*$", "");
        cleaned = cleaned.replaceAll("(?mi)^Without access to\\b[^\\n]*$", "");
        // Strip chatbot self-commentary about tool failures or attempt narratives
        cleaned = cleaned.replaceAll("(?mi)^I'?ve (attempted|tried)\\b[^\\n]*$", "");
        cleaned = cleaned.replaceAll("(?mi)^I must report that\\b[^\\n]*$", "");
        cleaned = cleaned.replaceAll("(?mi)^This appears to be (a )?[^\\n]*(system|issue)[^\\n]*$", "");
        cleaned = cleaned.replaceAll("(?mi)^Based on the repeated (tool failures|errors)[^\\n]*$", "");
        // Strip action items and system-internal recommendations
        cleaned = cleaned.replaceAll("(?mi)^To address (these|this)[^\\n]*$", "");
        cleaned = cleaned.replaceAll("(?mi)^(?:Additionally,\\s*)?[Ss]pecific attention must be[^\\n]*$", "");
        cleaned = cleaned.replaceAll("(?i),?\\s*a manual (?:valuation |update |review )*(?:update |review )*is required[^.]*", "");
        cleaned = cleaned.replaceAll("(?i)Resolving these data integrity[^.]*\\.", "");
        // Strip meta-references to source data
        cleaned = cleaned.replaceAll("(?i)\\s+in (?:the )?(?:provided text|this (?:dataset|summary)|the (?:provided|available) data)\\b", "");
        cleaned = cleaned.replaceAll("(?i),?\\s*not (?:fully )?captured in (?:the )?(?:available )?(?:this )?summary\\b[^.]*", "");
        cleaned = cleaned.replaceAll("(?i)(?:,?\\s*)?(?:as )?(?:indicated|suggested|shown) by (?:fields?|the (?:JSON|data|dataset))[^,\\.]*[,\\.]?", "");
        // Strip email addresses (personal data leak prevention)
        cleaned = cleaned.replaceAll("[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}", "");
        // Strip physical/contact address references from investor profiles
        cleaned = cleaned.replaceAll("(?i)(?:physical|contact|mailing)\\s+address\\s+(?:at|in)\\s+[^,.]+(?:,\\s*[^,.]+)*(?:,\\s*USA)?", "");
        // Normalize camelCase API field names that leak from tool responses
        cleaned = cleaned.replaceAll("\\bnumberOfShares\\b", "number of shares");
        cleaned = cleaned.replaceAll("\\bpercentageShareholding\\b", "percentage shareholding");
        cleaned = cleaned.replaceAll("\\bcumulativeContribution\\b", "cumulative contribution");
        cleaned = cleaned.replaceAll("\\bcumulativeDistribution\\b", "cumulative distribution");
        cleaned = cleaned.replaceAll("\\bfairMarketValue\\b", "fair market value");
        cleaned = cleaned.replaceAll("\\bgrossIrr\\b", "gross IRR");
        // Strip internal category codes
        cleaned = cleaned.replaceAll("\\bOP_EXP\\b", "operational expenses");
        // Strip internal system module/section references
        cleaned = cleaned.replaceAll("(?i)\\s+(?:in|from|within)\\s+the\\s+(?:drawdown|distribution)\\s+(?:module|section|snapshot)\\b", "");
        // Normalize internal system terminology that leaks into client-facing prose
        cleaned = cleaned.replaceAll("(?i)\\bdata ingestion\\b", "data entry");
        cleaned = cleaned.replaceAll("(?i)\\bsimulation pipeline\\b", "valuation process");
        cleaned = cleaned.replaceAll("(?i)\\bcentral reporting (?:engine|database|platform)\\b", "reporting system");
        cleaned = cleaned.replaceAll("(?i)\\bthe system indicates that\\b", "current records show that");
        cleaned = cleaned.replaceAll("(?i),?\\s*a data integrity issue where\\b", " lacks");
        // Strip internal committee type codes like "(COD)"
        cleaned = cleaned.replaceAll("(?i)\\s*\\(COD\\)", "");
        // Strip action-item phrasing about manual field updates
        cleaned = cleaned.replaceAll("(?i)(?:,?\\s*)?the reliance on manual updates for specific fields[^.]*\\.", "");
        // Strip internal "test scenario environment" references
        cleaned = cleaned.replaceAll("(?i)\\ba specific test scenario environment[^.]*", "");
        cleaned = cleaned.replaceAll("(?i)\\brather than historical transactional activity[^.]*", "");
        // Normalize internal API field names
        cleaned = cleaned.replaceAll("(?i)\\bemployment ratio fields?\\b", "employment metrics");
        // Strip model data-analysis commentary that should not appear in client-facing reports
        cleaned = cleaned.replaceAll("(?mi)^This discrepancy suggests\\b[^\\n]*$", "");
        cleaned = cleaned.replaceAll("(?mi)^It is important to note that the capital figures\\b[^\\n]*$", "");
        cleaned = cleaned.replaceAll("(?mi)^This (?:unique classification|structure|pattern|unusual structure) implies\\b[^\\n]*$", "");
        cleaned = cleaned.replaceAll("(?mi)^The fund'?s?[^\\n]*(?:appears to (?:rely on|function as|imply)|may (?:introduce|reflect|suggest))[^\\n]*$", "");
        cleaned = cleaned.replaceAll("(?i),?\\s*warrants continued monitoring[^.]*", "");
        // Strip "Specific attention was drawn to..." (governance/compliance internal commentary)
        cleaned = cleaned.replaceAll("(?mi)^[Ss]pecific attention was drawn to\\b[^\\n]*$", "");
        // Strip test/placeholder notice references
        cleaned = cleaned.replaceAll("(?i)\\bappears to be a placeholder or test entry[^.]*", "");
        cleaned = cleaned.replaceAll("(?i)\\ban? (?:internal )?test(?:\\s+or\\s+placeholder)? (?:notice|entry|template)[^.]*", "");
        cleaned = cleaned.replaceAll("(?i)\\bsuggests? an internal validation of (?:the )?distribution logic[^.]*", "");
        // Strip investor AUM disclosure (internal system field)
        cleaned = cleaned.replaceAll("(?i)(?:with )?a reported AUM of[^,.;]*", "");
        // Strip contact personnel location references from investor data
        cleaned = cleaned.replaceAll("(?i),?\\s*(?:with )?personnel linked to [^.]+", "");
        // Strip "registered within the system" internal system references
        cleaned = cleaned.replaceAll("(?i),?\\s*(?:who are )?registered within the system\\b[^.]*", "");
        // Strip pre-processing state references
        cleaned = cleaned.replaceAll("(?i)\\bpre-processing state(?:\\s+of the data)?\\b[^.]*", "");
        // Strip "current data snapshot" internal analysis references
        cleaned = cleaned.replaceAll("(?i)\\bthe current (?:data )?snapshot (?:captures|reflects)[^.]*", "");
        // Strip "capital release and ledger reconciliation" internal terminology
        cleaned = cleaned.replaceAll("(?i)\\bcapital release and ledger reconciliation\\b[^.]*", "");

        return cleaned;
    }

    private String formatIntoHtmlParagraphs(String content) {
        if (content == null || content.isEmpty()) return "";

        String[] lines = content.split("\\n");
        StringBuilder html = new StringBuilder();

        int i = 0;
        while (i < lines.length) {
            String trimmed = lines[i].trim();
            if (trimmed.isEmpty()) { i++; continue; }

            if (trimmed.startsWith("|")) {
                List<String> tableLines = new ArrayList<>();
                while (i < lines.length && lines[i].trim().startsWith("|")) {
                    tableLines.add(lines[i].trim());
                    i++;
                }
                html.append(buildHtmlTable(tableLines));
                continue;
            }

            if (trimmed.startsWith("### ")) {
                html.append("      <h4>").append(escapeHtml(trimmed.substring(4).trim())).append("</h4>\n");
            } else if (trimmed.startsWith("## ")) {
                html.append("      <h3>").append(escapeHtml(trimmed.substring(3).trim())).append("</h3>\n");
            } else {
                html.append("      <p>").append(escapeHtml(trimmed)).append("</p>\n");
            }
            i++;
        }

        return html.toString();
    }

    private String buildHtmlTable(List<String> tableLines) {
        if (tableLines.isEmpty()) return "";

        StringBuilder table = new StringBuilder();
        table.append("      <table style=\"border-collapse:collapse;width:100%;margin:8px 0;font-size:0.9em;\">\n");

        boolean headerRendered = false;
        boolean bodyOpen = false;
        Set<Integer> idColumnIndices = new java.util.HashSet<>();

        for (String line : tableLines) {
            // Separator row like |---|---| — marks end of header
            if (line.replaceAll("[|\\s:\\-]", "").isEmpty()) {
                if (!headerRendered) headerRendered = true;
                continue;
            }

            List<String> cells = new ArrayList<>();
            for (String cell : line.split("\\|", -1)) {
                String c = cell.trim();
                if (!c.isEmpty()) cells.add(c);
            }

            if (!headerRendered) {
                for (int ci = 0; ci < cells.size(); ci++) {
                    String h = cells.get(ci).toLowerCase();
                    if (h.equals("id") || h.endsWith(" id") || h.startsWith("id ")) {
                        idColumnIndices.add(ci);
                    }
                }
                table.append("        <thead><tr>\n");
                for (int ci = 0; ci < cells.size(); ci++) {
                    if (idColumnIndices.contains(ci)) continue;
                    table.append("          <th style=\"border:1px solid #ccc;padding:6px 10px;background:#f0f0f0;text-align:left;\">")
                         .append(escapeHtml(cells.get(ci))).append("</th>\n");
                }
                table.append("        </tr></thead>\n");
                headerRendered = true;
            } else {
                if (!bodyOpen) {
                    table.append("        <tbody>\n");
                    bodyOpen = true;
                }
                table.append("          <tr>\n");
                for (int ci = 0; ci < cells.size(); ci++) {
                    if (idColumnIndices.contains(ci)) continue;
                    table.append("            <td style=\"border:1px solid #ccc;padding:6px 10px;\">")
                         .append(escapeHtml(cells.get(ci))).append("</td>\n");
                }
                table.append("          </tr>\n");
            }
        }

        if (bodyOpen) table.append("        </tbody>\n");
        table.append("      </table>\n");
        return table.toString();
    }

    @Override
    public Flux<String> generateHtmlReportStream(OutlineDto outline, String templateId, String reportTitle) {
        TemplateStyleConfig template = templateRegistry.getTemplate(templateId);
        return Flux.create(emitter -> {
            try {
                List<ReportSection> sectionList = outline.sections();
                List<SectionContent> sections = new ArrayList<>();
                int total = sectionList.size();

                emitter.next(progressEvent(0, total, "Initializing..."));
                ReportContext ctx = buildReportContext(reportTitle, outline);

                for (int i = 0; i < total; i++) {
                    ReportSection section = sectionList.get(i);
                    emitter.next(progressEvent(i + 1, total, section.title()));
                    sections.add(generateSectionContent(section, reportTitle, ctx));
                }

                String html = buildHtmlDocument(reportTitle, dropEmptySections(sections), template);
                emitter.next(completeEvent(html));
                emitter.complete();
            } catch (Exception e) {
                log.error("Streaming report generation failed", e);
                emitter.next(errorEvent(e.getMessage()));
                emitter.complete();
            }
        });
    }

    @Override
    public String streamReport(OutlineDto outline, String templateId, String reportTitle, Consumer<String> onEvent) {
        TemplateStyleConfig template = templateRegistry.getTemplate(templateId);
        List<ReportSection> sectionList = outline.sections();
        int total = sectionList.size();
        List<SectionContent> sections = new ArrayList<>();

        onEvent.accept(progressEvent(0, total, "Initializing..."));
        ReportContext ctx = buildReportContext(reportTitle, outline);

        for (int i = 0; i < total; i++) {
            ReportSection section = sectionList.get(i);
            onEvent.accept(progressEvent(i + 1, total, section.title()));
            sections.add(generateSectionContent(section, reportTitle, ctx));
        }

        String html = buildHtmlDocument(reportTitle, dropEmptySections(sections), template);
        onEvent.accept(completeEvent(html));
        return html;
    }

    private String progressEvent(int current, int total, String title) {
        try {
            return objectMapper.writeValueAsString(new ProgressEvent("progress", current, total, title == null ? "" : title));
        } catch (JsonProcessingException e) {
            log.warn("progressEvent serialization failed", e);
            return "{\"type\":\"progress\"}";
        }
    }

    private String completeEvent(String html) {
        try {
            return objectMapper.writeValueAsString(new CompleteEvent("complete", html == null ? "" : html));
        } catch (JsonProcessingException e) {
            log.warn("completeEvent serialization failed", e);
            return "{\"type\":\"error\",\"message\":\"serialization failed\"}";
        }
    }

    private String errorEvent(String message) {
        try {
            return objectMapper.writeValueAsString(new ErrorEvent("error", message == null ? "" : message));
        } catch (JsonProcessingException e) {
            return "{\"type\":\"error\",\"message\":\"unknown error\"}";
        }
    }

    @Override
    public ReportEditResponseDto editReport(String prompt, String currentHtml) {
        String userMessage = "EDIT REQUEST: " + prompt + "\n\nCURRENT HTML:\n" + currentHtml;
        try {
            String response = simpleChatClient.prompt()
                .system(ReportingPrompt.REPORT_EDIT_SYSTEM_PROMPT)
                .user(userMessage)
                .call()
                .content();

            if (response == null || response.isBlank()) {
                return new ReportEditResponseDto("MESSAGE", null,
                    "I wasn't able to apply that change. Please try rephrasing.");
            }

            String trimmed = response.trim();
            if (trimmed.startsWith("<!DOCTYPE") || trimmed.startsWith("<html") || trimmed.startsWith("<HTML")) {
                return new ReportEditResponseDto("HTML", trimmed, null);
            }

            return new ReportEditResponseDto("MESSAGE", null, trimmed);
        } catch (Exception e) {
            log.error("Report editing failed", e);
            return new ReportEditResponseDto("MESSAGE", null,
                "Something went wrong while editing the report. Please try again.");
        }
    }

    private record ProgressEvent(String type, int current, int total, String title) {}
    private record CompleteEvent(String type, String html) {}
    private record ErrorEvent(String type, String message) {}
    private record SectionContent(String title, String content, List<String> subsections, String extrasHtml) {}
}
