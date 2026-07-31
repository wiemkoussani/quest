package com.africinvest.erp.service.impl.ai.reporting;

import com.africinvest.erp.agentic.model.agent.EntityResponseModelDTO;
import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.agentic.model.committee.CommitteeMeetingMiniModelDTO;
import com.africinvest.erp.agentic.model.compliance.ComplianceAlertEventModelDTO;
import com.africinvest.erp.agentic.model.compliance.ComplianceRuleEventModelDTO;
import com.africinvest.erp.agentic.model.deal.DealDetailsModelDTO;
import com.africinvest.erp.agentic.model.deal.TeamMemberModelDTO;
import com.africinvest.erp.agentic.model.fund.FundDetailsModelDTO;
import com.africinvest.erp.agentic.model.investor.InvestorMainModelDTO;
import com.africinvest.erp.agentic.model.investor.InvestorOverviewModelDTO;
import com.africinvest.erp.agentic.reporting.model.DataPoint;
import com.africinvest.erp.agentic.reporting.model.ExtractedEntities;
import com.africinvest.erp.agentic.reporting.model.GatheredData;
import com.africinvest.erp.agentic.tool.committeeTool.ICommitteeTool;
import com.africinvest.erp.agentic.tool.companyTool.ICompanyTool;
import com.africinvest.erp.agentic.tool.compliance.ComplianceTool;
import com.africinvest.erp.agentic.tool.dealTool.IDealTool;
import com.africinvest.erp.agentic.tool.fundRaisingTool.IFundRaisingTool;
import com.africinvest.erp.agentic.tool.fundTool.IFundSearchTool;
import com.africinvest.erp.agentic.tool.fundTool.IFundTool;
import com.africinvest.erp.agentic.tool.investorTool.InvestorSearchTool;
import com.africinvest.erp.agentic.tool.investorTool.InvestorTool;
import com.africinvest.erp.agentic.tool.portfolioTool.IPortfolioTool;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.dto.company.CompanyAgentDto;
import com.africinvest.erp.dto.company.CompanyAgentFinancialHighlights;
import com.africinvest.erp.dto.company.CompanyAgentOwnerInfo;
import com.africinvest.erp.dto.company.CompanyAgentSectorInfo;
import com.africinvest.erp.dto.deal.DealPortfolioWithPerformanceSimulationDto;
import com.africinvest.erp.dto.esg.ESGActionPlanDto;
import com.africinvest.erp.dto.fund.CapitalCallAndDistDto;
import com.africinvest.erp.dto.fund.FundCompaniesMetricsDto;
import com.africinvest.erp.dto.fundRaising.FundRaisingGridDto;
import com.africinvest.erp.enumerations.InvestorCashflowCategoryGroupEnum;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.parameter.CountryRepository;
import com.africinvest.erp.service.ai.reporting.IReportDataGatherService;
import com.africinvest.erp.service.portfolio.IPortfolioService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Deterministic grounding shared by template-fill and from-scratch generation. Builds a clean
 * {@code {label: value}} snapshot per entity by calling the domain tools IN CODE (never the model),
 * keyed by the data each entity actually HAS — so it generalises across templates and report forms.
 *
 * <p>Extracted verbatim from the proven template-fill gather; the resolve/narrate machinery stays
 * in {@code TemplateReportServiceImpl}, which now delegates its gather here.</p>
 */
@Slf4j
@Service
public class ReportDataGatherServiceImpl implements IReportDataGatherService {

    /** First 4-digit year in a date string (e.g. "2014-03-01" -> "2014"). */
    private static final Pattern YEAR_PATTERN = Pattern.compile("\\b(19|20)\\d{2}\\b");

    /** Getter names that are technical plumbing, never report facts. */
    // Reflective-sweep denylist. Beyond technical plumbing (ids/audit flags), this also drops fields
    // that are real data but do NOT belong in a formal report body — contact emails (e.g. a team
    // mailbox) and internal registry identifiers (incorporation number) — which the sweep would
    // otherwise dump into a fund/company profile section. Curated identity facts are still added by
    // the explicit put() calls; this only trims the reflective tail.
    private static final Pattern TECHNICAL_FIELD = Pattern.compile(
            "(?i)^(id|class)$|Id$|^(audit|disabled|confidential|empty|active)|email$|incorporationNumber");

    /** Dataset key for the shareholder → ownership-% series a chart mark resolves against. */
    private static final String DATASET_SHAREHOLDING = "Shareholding structure";

    private final ICompanyTool companyTool;
    private final IDealTool dealTool;
    private final IPortfolioTool portfolioTool;
    private final IFundTool fundTool;
    private final IFundSearchTool fundSearchTool;
    private final InvestorTool investorTool;
    private final InvestorSearchTool investorSearchTool;
    private final ICommitteeTool committeeTool;
    private final ComplianceTool complianceTool;
    private final IFundRaisingTool fundRaisingTool;
    private final IPortfolioService portfolioService;
    private final CompanyRepository companyRepository;
    private final CountryRepository countryRepository;
    private final DealRepository dealRepository;
    /** Isolates the read-only gather from the request transaction (see {@link #gather}). */
    private final TransactionTemplate gatherTransaction;

    public ReportDataGatherServiceImpl(
            ICompanyTool companyTool,
            IDealTool dealTool,
            IPortfolioTool portfolioTool,
            IFundTool fundTool,
            IFundSearchTool fundSearchTool,
            InvestorTool investorTool,
            InvestorSearchTool investorSearchTool,
            ICommitteeTool committeeTool,
            ComplianceTool complianceTool,
            IFundRaisingTool fundRaisingTool,
            IPortfolioService portfolioService,
            CompanyRepository companyRepository,
            CountryRepository countryRepository,
            DealRepository dealRepository,
            PlatformTransactionManager transactionManager) {
        this.companyTool = companyTool;
        this.dealTool = dealTool;
        this.portfolioTool = portfolioTool;
        this.fundTool = fundTool;
        this.fundSearchTool = fundSearchTool;
        this.investorTool = investorTool;
        this.investorSearchTool = investorSearchTool;
        this.committeeTool = committeeTool;
        this.complianceTool = complianceTool;
        this.fundRaisingTool = fundRaisingTool;
        this.portfolioService = portfolioService;
        this.companyRepository = companyRepository;
        this.countryRepository = countryRepository;
        this.dealRepository = dealRepository;
        this.gatherTransaction = new TransactionTemplate(transactionManager);
        this.gatherTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    @Override
    public GatheredData gather(ExtractedEntities extracted) {
        return gather(extracted, Set.of());
    }

    @Override
    public GatheredData gather(ExtractedEntities extracted, Set<String> agents) {
        Map<String, List<DataPoint>> datasets = new LinkedHashMap<>();
        Set<String> ag = agents == null ? Set.of() : agents;
        Map<String, Map<String, String>> snapshots = gatherSnapshotsIsolated(extracted, datasets, ag);
        return new GatheredData(snapshots, datasets);
    }

    @Override
    public List<Map<String, String>> gatherPortfolioCompanies(String fund) {
        List<Map<String, String>> out = new ArrayList<>();
        if (blank(fund)) return out;
        AtomicReference<List<Map<String, String>>> ref = new AtomicReference<>(out);
        try {
            gatherTransaction.executeWithoutResult(status -> ref.set(portfolioCompanyProfiles(fund)));
        } catch (Exception e) {
            log.warn("Portfolio-companies gather did not commit cleanly ({}) — keeping in-memory profiles",
                    e.toString());
        }
        return ref.get();
    }

    /**
     * Compact per-company profiles from the fund's portfolio rows alone — name, sector, country,
     * investment, vintage, business description, status — with no per-company tool calls. Cheap
     * enough to run for every holding, and enough to write a "company highlights" section from.
     */
    private List<Map<String, String>> portfolioCompanyProfiles(String fund) {
        List<Map<String, String>> out = new ArrayList<>();
        try {
            var wrapper = fundTool.getFundPortfolio(fund);
            List<DealPortfolioWithPerformanceSimulationDto> rows = wrapper == null ? null : wrapper.getList();
            if (rows == null) return out;
            for (DealPortfolioWithPerformanceSimulationDto r : rows) {
                if (r.getCompanyName() == null || r.getCompanyName().isBlank()) continue;
                Map<String, String> c = new LinkedHashMap<>();
                String currency = currencyOf(r);
                put(c, "Company name", r.getCompanyName().trim());
                put(c, "Sector", gicsName(r));
                if (r.getCountry() != null) {
                    put(c, "Country", firstNonBlank(r.getCountry().getName(), r.getCountry().getCountry()));
                }
                put(c, "Total investment", totalInvestmentOf(r, currency));
                put(c, "Status", humanizeEnum(r.getDealStatus()));
                put(c, "Business description",
                        stripHtml(firstNonBlank(r.getBusinessDescription(), r.getCompanyDescription())));
                if (r.getPortfolioSimulation() != null) {
                    put(c, "Year of investment", epochYear(r.getPortfolioSimulation().getFirstInvestmentDate()));
                    put(c, "Percentage ownership", percentOf(r.getPortfolioSimulation().getHeld()));
                }
                if (c.size() > 1) out.add(c);
            }
        } catch (Exception e) {
            log.debug("getFundPortfolio failed for {}: {}", fund, e.toString());
        }
        log.info("Gathered {} compact portfolio-company profile(s) for fund '{}'", out.size(), fund);
        return out;
    }

    // -------------------------------------------------------------------------
    // Data-availability probe (drives outline pruning — see IReportDataGatherService)
    // -------------------------------------------------------------------------

    @Override
    public Map<String, String> probeAvailability(ExtractedEntities extracted) {
        Map<String, String> out = new LinkedHashMap<>();
        if (extracted == null) return out;
        try {
            gatherTransaction.executeWithoutResult(status -> probeInto(extracted, out));
        } catch (Exception e) {
            log.warn("Availability probe did not commit cleanly ({}) — keeping in-memory signals",
                    e.toString());
        }
        return out;
    }

    private void probeInto(ExtractedEntities extracted, Map<String, String> out) {
        // Probe every entity the request names — a report can be keyed to more than one
        // (e.g. a capital account statement names both a fund and an investor).
        if (notEmpty(extracted.funds())) probeFund(extracted.funds().get(0), out);
        if (notEmpty(extracted.deals())) probeDeal(extracted.deals().get(0), out);
        if (notEmpty(extracted.companies())) probeCompany(extracted.companies().get(0), out);
        if (notEmpty(extracted.investors())) probeInvestor(extracted.investors().get(0), out);
        if (notEmpty(extracted.committees())) probeCommittee(extracted.committees().get(0), out);
    }

    private static String avail(boolean present, String missingNote) {
        return present ? "AVAILABLE" : "NOT AVAILABLE" + (missingNote == null ? "" : " — " + missingNote);
    }

    /** Probes which fund-report topics have backing data, as crisp AVAILABLE/NOT AVAILABLE signals. */
    private void probeFund(String fund, Map<String, String> out) {
        boolean profile = false, metrics = false, perCompanyPerf = false, hasSector = false, hasGeo = false;
        int companies = 0, movements = 0;
        double paidIn = 0, fmv = 0;
        try {
            var resp = fundTool.getFundDetails(fund);
            profile = resp != null && resp.getContent() != null && !resp.getContent().isEmpty();
        } catch (Exception e) {
            log.debug("probe getFundDetails failed for {}: {}", fund, e.toString());
        }
        try {
            var wrapper = fundTool.getFundPortfolio(fund);
            List<DealPortfolioWithPerformanceSimulationDto> rows = wrapper == null ? null : wrapper.getList();
            if (rows != null) {
                companies = (int) rows.stream()
                        .map(DealPortfolioWithPerformanceSimulationDto::getCompanyName)
                        .filter(n -> n != null && !n.isBlank()).map(String::trim).distinct().count();
                perCompanyPerf = rows.stream().anyMatch(r -> {
                    var sim = r.getPortfolioSimulation();
                    return sim != null && ((sim.getOverallGrossIrr() != null && sim.getOverallGrossIrr() != 0d)
                            || sim.getFirstInvestmentDate() != null);
                });
                // A "sector & geographic exposure" section can only be filled if the rows actually carry
                // sector / country — a non-empty portfolio with all those fields blank cannot.
                hasSector = rows.stream().anyMatch(r -> !blank(gicsName(r)));
                hasGeo = rows.stream().anyMatch(r -> r.getCountry() != null
                        && !blank(firstNonBlank(r.getCountry().getName(), r.getCountry().getCountry())));
            }
        } catch (Exception e) {
            log.debug("probe getFundPortfolio failed for {}: {}", fund, e.toString());
        }
        try {
            var wrapper = fundTool.getFundCapitalCallsAndDistributions(fund);
            var rows = wrapper == null ? null : wrapper.getList();
            if (rows != null) {
                movements = rows.size();
                for (CapitalCallAndDistDto r : rows) {
                    if (cashflowGroup(r) == InvestorCashflowCategoryGroupEnum.CONTRIBUTION) {
                        paidIn += Math.abs(r.getAmount());
                    }
                }
            }
        } catch (Exception e) {
            log.debug("probe getFundCapitalCallsAndDistributions failed for {}: {}", fund, e.toString());
        }
        try {
            var resp = fundTool.getFundMetrics(fund);
            List<EntityResponseModelDTO<?, FundCompaniesMetricsDto>> list =
                    resp == null ? null : (List<EntityResponseModelDTO<?, FundCompaniesMetricsDto>>) (List<?>) resp.getContent();
            if (list != null && !list.isEmpty() && list.get(0) != null && list.get(0).getData() != null) {
                var sim = list.get(0).getData().getSimulation();
                var pp = sim == null ? null : sim.getPortfolioPerformance();
                if (pp != null) {
                    fmv = pp.getFmv();
                    metrics = (pp.getOverallGrossIrr() != null && pp.getOverallGrossIrr() != 0d)
                            || pp.getFmv() != 0d || pp.getOverallCostMultiple() != 0f
                            || pp.getRealizedProceeds() != 0d || pp.getOverallCapitalGain() != 0d;
                }
            }
        } catch (Exception e) {
            log.debug("probe getFundMetrics failed for {}: {}", fund, e.toString());
        }

        put(out, "Fund profile & identity", profile ? "AVAILABLE" : "NOT AVAILABLE");
        put(out, "Fund return metrics (gross IRR, cost multiple, FMV, capital gain)",
                metrics ? "AVAILABLE" : "NOT AVAILABLE — fund has no valuations recorded");
        // Derived multiples depend on grounded inputs: DPI needs paid-in capital, RVPI/TVPI need FMV.
        String derived;
        if (paidIn <= 0) derived = "NOT AVAILABLE — no paid-in capital recorded";
        else if (fmv > 0) derived = "AVAILABLE — DPI, RVPI and TVPI";
        else derived = "PARTIAL — DPI only (RVPI/TVPI need an FMV the fund has not recorded)";
        put(out, "Derived return multiples (TVPI / DPI / RVPI)", derived);
        put(out, "Capital activity (capital calls & distributions)",
                movements > 0 ? "AVAILABLE — " + movements + " movements" : "NOT AVAILABLE");
        // Only advertise the exposure dimensions the rows can actually back, so the outline does not
        // promise a sector or geographic breakdown that would render empty.
        String composition;
        if (companies <= 0) {
            composition = "NOT AVAILABLE";
        } else if (hasSector && hasGeo) {
            composition = "AVAILABLE — " + companies + " portfolio companies, with sector and geographic data";
        } else if (hasSector) {
            composition = "PARTIAL — " + companies
                    + " portfolio companies with sector data only (no geographic data recorded)";
        } else if (hasGeo) {
            composition = "PARTIAL — " + companies
                    + " portfolio companies with geographic data only (no sector data recorded)";
        } else {
            composition = "PARTIAL — " + companies
                    + " portfolio companies, but no sector or geographic breakdown recorded";
        }
        put(out, "Portfolio composition (sector & geographic exposure)", composition);
        put(out, "Per-company performance (top performers, deal maturity)",
                perCompanyPerf ? "AVAILABLE" : "NOT AVAILABLE — no per-company IRR or investment dates recorded");
    }

    /** Probes a deal-centric report (e.g. IC memo): basics + main-term narratives. */
    private void probeDeal(String deal, Map<String, String> out) {
        String name = canonicalizeDealName(deal);
        boolean profile = false;
        try {
            var resp = dealTool.getDealDetails(name);
            profile = resp != null && resp.getContent() != null && !resp.getContent().isEmpty();
        } catch (Exception e) {
            log.debug("probe getDealDetails failed for {}: {}", name, e.toString());
        }
        boolean narratives = false;
        try {
            narratives = !dealNarratives(name).isEmpty();
        } catch (Exception e) {
            log.debug("probe dealNarratives failed for {}: {}", name, e.toString());
        }
        put(out, "Deal profile (size, type, status, fund & company)", avail(profile, "deal not resolvable"));
        put(out, "Deal main terms (investment thesis, risks, use of funds)",
                avail(narratives, "no narrative terms recorded for this deal"));
    }

    /** Probes a company-centric report: profile + financial highlights. */
    private void probeCompany(String company, Map<String, String> out) {
        boolean profile = false, financials = false;
        try {
            profile = firstContent(companyTool.getCompanyDetails(company)) != null;
        } catch (Exception e) {
            log.debug("probe getCompanyDetails failed for {}: {}", company, e.toString());
        }
        try {
            CompanyAgentFinancialHighlights fin = firstContent(companyTool.getCompanyFinancials(company));
            financials = fin != null && (nz(fin.getRevenue()) || nz(fin.getEbitda()) || nz(fin.getNetIncome())
                    || nz(fin.getTotalAssets()) || nz(fin.getEquity()) || nz(fin.getNetDebt()));
        } catch (Exception e) {
            log.debug("probe getCompanyFinancials failed for {}: {}", company, e.toString());
        }
        put(out, "Company profile (sector, country, status, owners)", avail(profile, "company not resolvable"));
        put(out, "Company financials (revenue, EBITDA, net income, assets)",
                avail(financials, "company has no financial data recorded"));
    }

    /** Probes an investor (LP) report: profile + commitments/performance overview. */
    private void probeInvestor(String investor, Map<String, String> out) {
        boolean profile = false, performance = false;
        try {
            var resp = investorTool.getInvestorMain(investor);
            profile = resp != null && resp.getContent() != null && !resp.getContent().isEmpty();
        } catch (Exception e) {
            log.debug("probe getInvestorMain failed for {}: {}", investor, e.toString());
        }
        try {
            var resp = investorTool.getInvestorOverview(investor);
            var list = resp == null ? null : resp.getContent();
            if (list != null && !list.isEmpty() && list.get(0) != null && list.get(0).getData() != null) {
                InvestorOverviewModelDTO o = list.get(0).getData();
                performance = nz(o.getCommitted()) || nz(o.getPaidIn()) || nz(o.getDistributed())
                        || nz(o.getFmvRemaining()) || nz(o.getTotalInvested());
            }
        } catch (Exception e) {
            log.debug("probe getInvestorOverview failed for {}: {}", investor, e.toString());
        }
        put(out, "Investor profile (type, category, AUM, country)", avail(profile, "investor not resolvable"));
        put(out, "Investor commitments & performance (committed, paid-in, distributed, FMV, multiple)",
                avail(performance, "no commitment or performance figures recorded"));
    }

    /** Probes a committee/governance report: matching committee meetings. */
    private void probeCommittee(String committee, Map<String, String> out) {
        int meetings = 0;
        try {
            List<CommitteeMeetingMiniModelDTO> all = committeeTool.getAllCommitteeList();
            if (all != null && !all.isEmpty()) {
                String want = normKey(committee);
                long matched = all.stream().filter(m -> want.isEmpty()
                        || normKey(m.getCommitteeType()).contains(want)
                        || normKey(m.getDealName()).contains(want)
                        || normKey(m.getFundName()).contains(want)).count();
                meetings = (int) (matched == 0 ? all.size() : matched);
            }
        } catch (Exception e) {
            log.debug("probe getAllCommitteeList failed for {}: {}", committee, e.toString());
        }
        put(out, "Committee meetings (decisions, dates, related deals)",
                meetings > 0 ? "AVAILABLE — " + meetings + " meetings" : "NOT AVAILABLE");
    }

    /** True when a boxed number is present and non-zero. */
    private static boolean nz(Double v) {
        return v != null && v != 0d;
    }

    // -------------------------------------------------------------------------
    // Snapshot gather (isolated read-only transaction)
    // -------------------------------------------------------------------------

    /**
     * Runs the snapshot gather in its OWN transaction. Some agent tools mark the active transaction
     * rollback-only when they fail internally; the gather only READS, so the rollback itself is
     * harmless — but without isolation that mark poisons the request transaction. The gathered facts
     * live in memory and survive the rollback; a dirty commit is logged and swallowed.
     */
    private Map<String, Map<String, String>> gatherSnapshotsIsolated(
            ExtractedEntities extracted, Map<String, List<DataPoint>> datasets, Set<String> agents) {
        AtomicReference<Map<String, Map<String, String>>> result =
                new AtomicReference<>(new LinkedHashMap<>());
        try {
            gatherTransaction.executeWithoutResult(status -> result.set(gatherSnapshots(extracted, datasets, agents)));
        } catch (Exception e) {
            log.warn("Snapshot gather transaction did not commit cleanly ({}) — keeping the in-memory facts",
                    e.toString());
        }
        return result.get();
    }

    private Map<String, Map<String, String>> gatherSnapshots(
            ExtractedEntities extracted, Map<String, List<DataPoint>> datasets, Set<String> agents) {
        Map<String, Map<String, String>> byRole = new LinkedHashMap<>();
        if (extracted == null) return byRole;
        if (notEmpty(extracted.companies())) {
            byRole.put(GatheredData.ROLE_COMPANY, gatherCompany(extracted.companies().get(0), extracted, datasets));
        }
        if (notEmpty(extracted.funds())) {
            byRole.put(GatheredData.ROLE_FUND, gatherFund(extracted.funds().get(0), datasets));
        }
        if (notEmpty(extracted.deals())) {
            byRole.put(GatheredData.ROLE_DEAL, gatherDeal(extracted.deals().get(0)));
        }
        if (notEmpty(extracted.investors())) {
            byRole.put(GatheredData.ROLE_INVESTOR, gatherInvestor(extracted.investors().get(0)));
        }
        if (notEmpty(extracted.committees())) {
            byRole.put(GatheredData.ROLE_COMMITTEE, gatherCommittee(extracted.committees().get(0)));
        } else if (agents.contains("COMMITTEE")
                && (notEmpty(extracted.funds()) || notEmpty(extracted.deals()))) {
            // A report has a governance section but named no committee — gather the committee meetings
            // LINKED to the report's fund/deal (e.g. a fund annual report's Governance section). Strictly
            // scoped: no fund/deal-linked meetings → leave the role empty so the section says "not available".
            Map<String, String> c = gatherCommitteeForScope(
                    notEmpty(extracted.funds()) ? extracted.funds().get(0) : null,
                    notEmpty(extracted.deals()) ? extracted.deals().get(0) : null);
            if (!c.isEmpty()) byRole.put(GatheredData.ROLE_COMMITTEE, c);
        }
        // System-wide domains — gathered only when a section actually uses that agent (they are not
        // keyed to a named entity, so we don't fetch them for every report).
        if (agents.contains("COMPLIANCE")) {
            Map<String, String> c = gatherCompliance();
            if (!c.isEmpty()) byRole.put(GatheredData.ROLE_COMPLIANCE, c);
        }
        if (agents.contains("FUNDRAISING")) {
            Map<String, String> f = gatherFundraising(extracted.funds());
            if (!f.isEmpty()) byRole.put(GatheredData.ROLE_FUNDRAISING, f);
        }
        return byRole;
    }

    /** System-wide compliance posture: alert and rule counts plus their names. */
    private Map<String, String> gatherCompliance() {
        Map<String, String> facts = new LinkedHashMap<>();
        try {
            List<ComplianceAlertEventModelDTO> alerts = complianceTool.getComplianceAlerts();
            if (alerts != null && !alerts.isEmpty()) {
                put(facts, "Number of compliance alerts", String.valueOf(alerts.size()));
                put(facts, "Compliance alerts", joinCsv(alerts.stream()
                        .map(ComplianceAlertEventModelDTO::getName).toList()));
            }
        } catch (Exception e) {
            log.debug("getComplianceAlerts failed: {}", e.toString());
        }
        try {
            List<ComplianceRuleEventModelDTO> rules = complianceTool.getComplianceRules();
            if (rules != null && !rules.isEmpty()) {
                put(facts, "Number of compliance rules", String.valueOf(rules.size()));
                put(facts, "Compliance rules", joinCsv(rules.stream()
                        .map(ComplianceRuleEventModelDTO::getLabel).toList()));
            }
        } catch (Exception e) {
            log.debug("getComplianceRules failed: {}", e.toString());
        }
        log.info("Gathered compliance snapshot: {} facts", facts.size());
        return facts;
    }

    /** Fundraising pipeline: opportunity count, total amount, and opportunity names (fund-filtered if named). */
    private Map<String, String> gatherFundraising(List<String> funds) {
        Map<String, String> facts = new LinkedHashMap<>();
        try {
            List<String> fundFilter = (funds == null || funds.isEmpty()) ? null : funds;
            var resp = fundRaisingTool.getFundRaisingOpportunitiesList(
                    1, 200, null, null, null, null, fundFilter, null, null, null, null);
            var wrapper = resp == null ? null : resp.getContent();
            List<FundRaisingGridDto> list = wrapper == null ? null : wrapper.getList();
            if (list != null && !list.isEmpty()) {
                put(facts, "Number of fundraising opportunities", String.valueOf(list.size()));
                double total = 0;
                for (FundRaisingGridDto g : list) {
                    if (g.getAmount() != null) total += g.getAmount();
                }
                put(facts, "Total fundraising amount", formatMoney(total == 0 ? null : total, null));
                put(facts, "Fundraising opportunities", joinCsv(list.stream()
                        .map(FundRaisingGridDto::getFundRaisingName).toList()));
            }
        } catch (Exception e) {
            log.debug("getFundRaisingOpportunitiesList failed: {}", e.toString());
        }
        log.info("Gathered fundraising snapshot: {} facts", facts.size());
        return facts;
    }

    // -------------------------------------------------------------------------
    // Entity recovery — keeps grounding general when the weak extractor drops entities
    // -------------------------------------------------------------------------

    @Override
    public ExtractedEntities recover(ExtractedEntities extracted, String subject) {
        if (extracted == null || subject == null || subject.isBlank()) return extracted;
        AtomicReference<ExtractedEntities> ref = new AtomicReference<>(extracted);
        try {
            gatherTransaction.executeWithoutResult(s -> ref.set(recoverAll(extracted, subject.toLowerCase())));
        } catch (Exception e) {
            log.warn("Entity recovery did not commit cleanly ({}) — keeping best-effort result", e.toString());
        }
        return ref.get();
    }

    private ExtractedEntities recoverAll(ExtractedEntities e, String lowerSubject) {
        e = recoverFundEntity(e, lowerSubject);
        e = recoverCompanyEntity(e, lowerSubject);
        e = recoverDealEntity(e, lowerSubject);
        e = recoverInvestorEntity(e, lowerSubject);
        return e;
    }

    private ExtractedEntities recoverFundEntity(ExtractedEntities e, String lowerSubject) {
        List<String> names;
        try {
            names = fundSearchTool.getFundNames();
        } catch (Exception ex) {
            log.debug("Fund catalog fetch failed: {}", ex.toString());
            return e;
        }
        if (names == null || names.isEmpty()) return e;
        // Canonicalize an extracted-but-inexact fund name (e.g. the model returns "Alzà Fund" while the
        // catalog holds "Alzà"); otherwise every fund tool call misses and the report comes back empty.
        if (notEmpty(e.funds())) {
            String extracted = e.funds().get(0);
            String canon = canonicalCatalogMatch(extracted, names);
            if (canon != null && !canon.equalsIgnoreCase(extracted == null ? "" : extracted.trim())) {
                log.info("Canonicalized fund '{}' -> '{}' against the catalog", extracted, canon);
                return e.withFunds(List.of(canon));
            }
            return e;
        }
        // Recover from the subject when the extractor returned no fund at all.
        String best = null;
        for (String n : names) {
            if (mentioned(n, lowerSubject) && (best == null || n.length() > best.length())) best = n.trim();
        }
        if (best != null) log.info("Recovered fund '{}' from the subject", best);
        return best == null ? e : e.withFunds(List.of(best));
    }

    /**
     * Maps a possibly-inexact name to the catalog: exact normalized match first, else the longest
     * catalog name that is contained in / contains it (≥3 normalized chars). Null when nothing matches.
     */
    private static String canonicalCatalogMatch(String name, List<String> catalog) {
        if (name == null || name.isBlank()) return null;
        String want = normKey(name);
        if (want.isEmpty()) return null;
        for (String n : catalog) {
            if (n != null && normKey(n).equals(want)) return n.trim();   // already canonical
        }
        String best = null;
        for (String n : catalog) {
            if (n == null) continue;
            String k = normKey(n);
            if (k.length() >= 3 && (want.contains(k) || k.contains(want))
                    && (best == null || k.length() > normKey(best).length())) {
                best = n.trim();
            }
        }
        return best;
    }

    private ExtractedEntities recoverCompanyEntity(ExtractedEntities e, String lowerSubject) {
        if (notEmpty(e.companies())) return e;
        String found = null;
        String fund = firstFund(e);
        if (fund != null) {
            try {
                var w = fundTool.getFundPortfolio(fund);
                List<DealPortfolioWithPerformanceSimulationDto> rows = w == null ? null : w.getList();
                if (rows != null) {
                    for (DealPortfolioWithPerformanceSimulationDto r : rows) {
                        if (mentioned(r.getCompanyName(), lowerSubject)) { found = r.getCompanyName().trim(); break; }
                    }
                }
            } catch (Exception ex) {
                log.debug("Company recovery via fund portfolio failed: {}", ex.toString());
            }
        }
        if (found == null) {
            for (String token : lowerSubject.split("\\s+")) {
                String t = token.replaceAll("[^a-z0-9]", "");
                if (t.length() < 4) continue;
                try {
                    List<CompanyAgentDto> res = companyTool.searchByName(t);
                    if (res != null) {
                        String m = res.stream().map(CompanyAgentDto::getName)
                                .filter(n -> mentioned(n, lowerSubject)).findFirst().orElse(null);
                        if (m != null) { found = m.trim(); break; }
                    }
                } catch (Exception ex) {
                    log.debug("Company search failed for {}: {}", t, ex.toString());
                }
            }
        }
        if (found != null) log.info("Recovered company '{}' from the subject", found);
        return found == null ? e : e.withCompanies(List.of(found));
    }

    private ExtractedEntities recoverDealEntity(ExtractedEntities e, String lowerSubject) {
        if (notEmpty(e.deals())) return e;
        String best = null;
        try {
            var resp = portfolioTool.getPortfolioDealNames();
            List<String> names = resp == null ? null : resp.getContent();
            if (names != null) {
                for (String n : names) {
                    if (mentioned(n, lowerSubject) && (best == null || n.length() > best.length())) best = n.trim();
                }
            }
        } catch (Exception ex) {
            log.debug("Deal recovery failed: {}", ex.toString());
        }
        if (best != null) log.info("Recovered deal '{}' from the subject", best);
        return best == null ? e : e.withDeals(List.of(best));
    }

    private ExtractedEntities recoverInvestorEntity(ExtractedEntities e, String lowerSubject) {
        if (notEmpty(e.investors())) return e;
        String best = null;
        try {
            List<String> names = investorSearchTool.getAllInvestorNames();
            if (names != null) {
                for (String n : names) {
                    if (mentioned(n, lowerSubject) && (best == null || n.length() > best.length())) best = n.trim();
                }
            }
        } catch (Exception ex) {
            log.debug("Investor recovery failed: {}", ex.toString());
        }
        if (best != null) log.info("Recovered investor '{}' from the subject", best);
        return best == null ? e : e.withInvestors(List.of(best));
    }

    /** True when a (≥3-char) catalog name occurs in the already-lowercased subject. */
    private static boolean mentioned(String name, String lowerSubject) {
        if (name == null) return false;
        String n = name.trim().toLowerCase();
        return n.length() >= 3 && lowerSubject.contains(n);
    }

    private static boolean notEmpty(List<String> names) {
        return names != null && !names.isEmpty();
    }

    // -------------------------------------------------------------------------
    // Per-entity gather
    // -------------------------------------------------------------------------

    /** Gathers a company's profile plus its in-portfolio deal facts. */
    private Map<String, String> gatherCompany(String requested, ExtractedEntities extracted,
                                              Map<String, List<DataPoint>> datasets) {
        Map<String, String> facts = new LinkedHashMap<>();

        String name = requested, country = null, year = null, sector = null, stage = null,
                employees = null, entrepreneurs = null, companyCurrency = null, website = null;
        CompanyAgentDto dto = null;
        try {
            dto = firstContent(companyTool.getCompanyDetails(requested));
            if (dto != null) {
                name = firstNonBlank(dto.getName(), requested);
                country = dto.getFullAddress() == null ? null : dto.getFullAddress().getCountry();
                year = yearOf(dto.getDateOfStartOfActivity());
                sector = sectorOf(dto);
                stage = humanizeEnum(firstNonBlank(dto.getDynamicStatus(), dto.getStatus()));
                employees = dto.getNumberOfEmployees() == null ? null : String.valueOf(dto.getNumberOfEmployees());
                entrepreneurs = ownersOf(dto);
                companyCurrency = dto.getCurrency();
                website = dto.getWebsite();
            }
        } catch (Exception e) {
            log.debug("getCompanyDetails failed for {}: {}", requested, e.toString());
        }

        CompanyAgentFinancialHighlights fin = null;
        try {
            fin = firstContent(companyTool.getCompanyFinancials(requested));
            if (fin != null) {
                put(facts, "Revenue", formatMoney(fin.getRevenue(), companyCurrency));
                put(facts, "Turnover", formatMoney(fin.getTurnover(), companyCurrency));
                put(facts, "EBITDA", formatMoney(fin.getEbitda(), companyCurrency));
                put(facts, "Net income", formatMoney(fin.getNetIncome(), companyCurrency));
                put(facts, "Total assets", formatMoney(fin.getTotalAssets(), companyCurrency));
                put(facts, "Net debt", formatMoney(fin.getNetDebt(), companyCurrency));
                put(facts, "Equity", formatMoney(fin.getEquity(), companyCurrency));
                put(facts, "Net equity", formatMoney(fin.getNetEquity(), companyCurrency));
                put(facts, "Number of board seats",
                        fin.getNumberOfBoardSeats() == null ? null : trimDecimal(fin.getNumberOfBoardSeats()));
            }
        } catch (Exception e) {
            log.debug("getCompanyFinancials failed for {}: {}", requested, e.toString());
        }

        String totalInvestment = null, currency = null, business = null, yearInvested = null,
                investmentDate = null, percentOwnership = null;
        DealPortfolioWithPerformanceSimulationDto row = portfolioRow(firstFund(extracted), requested);
        if (row != null) {
            currency = currencyOf(row);
            totalInvestment = totalInvestmentOf(row, currency);
            business = stripHtml(firstNonBlank(row.getBusinessDescription(), row.getCompanyDescription()));
            if (blank(country) && row.getCountry() != null) {
                country = firstNonBlank(row.getCountry().getName(), row.getCountry().getCountry());
            }
            if (blank(sector)) sector = gicsName(row);
            if (row.getPortfolioSimulation() != null) {
                yearInvested = epochYear(row.getPortfolioSimulation().getFirstInvestmentDate());
                investmentDate = epochDate(row.getPortfolioSimulation().getFirstInvestmentDate());
                percentOwnership = percentOf(row.getPortfolioSimulation().getHeld());
            }
            // The simulation's held % is derived from held-history rows and reads 0 when a deal has
            // none — even though the deal carries an authoritative stored ownership %. Fall back to the
            // deal's own held value so "Percentage ownership" isn't blanked when the data actually exists.
            if (percentOwnership == null && row.getId() != null) {
                percentOwnership = dealHeldPercent(row.getId());
            }
        }

        if (blank(country)) country = companyCountry(name);
        if (blank(business)) business = companyBusinessDescription(name);

        String dealName = firstDealName(requested);
        if (dealName == null) dealName = dealNameByConvention(name, firstFund(extracted));
        if (dealName == null && row != null && row.getId() != null) {
            dealName = canonicalDealName(row.getId());
        }
        List<DataPoint> shareholding = gatherShareholding(name);
        if (!shareholding.isEmpty()) datasets.put(DATASET_SHAREHOLDING, shareholding);
        String[] actions = resolveActions(dealName);
        Map<String, String> dn = dealNarratives(dealName);
        String overseer = dealOverseer(dealName);
        String entrepreneursFact = firstNonBlank(dn.get("Officers and directors"), entrepreneurs);

        log.info("Gathered company snapshot for '{}': dealName={}, dealNarratives={}, overseer={}, percentOwnership={}",
                requested, dealName, dn.size(), overseer != null, percentOwnership);

        put(facts, "Company name", name);
        put(facts, "Year of investment", yearInvested);
        put(facts, "Investment date", investmentDate);
        put(facts, "Country of incorporation", country);
        put(facts, "Country", country);
        put(facts, "Year founded", year);
        put(facts, "Sector", sector);
        put(facts, "Development stage", stage);
        put(facts, "Number of FT employees", employees);
        put(facts, "Employees", employees);
        put(facts, "Website", website);
        put(facts, "Percentage ownership", percentOwnership);
        put(facts, "Deal overseer", overseer);
        put(facts, "Total investment", totalInvestment);
        put(facts, "Investment currency", currency);
        put(facts, "Business description", business);
        put(facts, "Entrepreneurs", entrepreneursFact);
        put(facts, "Implemented actions", actions[0]);
        put(facts, "Actions in progress", actions[1]);
        facts.putAll(dn);
        addBeanFacts(facts, dto);
        addBeanFacts(facts, fin);
        addBeanFacts(facts, row);
        return facts;
    }

    /** Gathers a fund's profile (identity, legal, key terms) plus a portfolio summary. */
    private Map<String, String> gatherFund(String fund, Map<String, List<DataPoint>> datasets) {
        Map<String, String> facts = new LinkedHashMap<>();
        try {
            var resp = fundTool.getFundDetails(fund);
            List<FundDetailsModelDTO> list = resp == null ? null : resp.getContent();
            if (list != null && !list.isEmpty()) {
                FundDetailsModelDTO d = list.get(0);
                put(facts, "Fund name", firstNonBlank(d.getFundName(), fund));
                put(facts, "Fund type", d.getFundType());
                put(facts, "Fund status", d.getFundStatus());
                put(facts, "Currency", d.getCurrency());
                put(facts, "Inception date", fmtDate(d.getInceptionDate()));
                put(facts, "Vintage year", yearOfDate(d.getInceptionDate()));
                put(facts, "First closing date", fmtDate(d.getFirstClosingDate()));
                put(facts, "Fund term date", fmtDate(d.getFundTermDate()));
                put(facts, "Total commitment", formatMoney(d.getTotalCommitment(), d.getCurrency()));
                put(facts, "Fund size", formatMoney(d.getTotalCommitment(), d.getCurrency()));
                put(facts, "Region", joinCsv(d.getRegions()));
                put(facts, "Jurisdiction", d.getFundJuridiction());
                put(facts, "Domicile", d.getFundJuridiction());
                // These DTO fields are free text that may contain HTML (e.g. "<p>…</p>") — strip it so a
                // raw tag never reaches the section facts (the reflective sweep already strips; explicit puts must too).
                put(facts, "Legal form", stripHtml(firstNonBlank(d.getLegalForm(), d.getDescriptionLegalForm())));
                put(facts, "Legal structure", stripHtml(firstNonBlank(d.getLegalForm(), d.getDescriptionLegalForm())));
                put(facts, "Management company", joinCsv(d.getManagementCompanies()));
                put(facts, "Fund manager", joinCsv(d.getManagementCompanies()));
                put(facts, "Auditor", d.getAuditor());
                put(facts, "Administrator", d.getAdministrator());
                put(facts, "Hurdle rate", d.getHurdleRate());
                put(facts, "Carried interest", stripHtml(d.getCarriedInterestArrangement()));
                addBeanFacts(facts, d);
            }
        } catch (Exception e) {
            log.debug("getFundDetails failed for {}: {}", fund, e.toString());
        }
        try {
            var wrapper = fundTool.getFundPortfolio(fund);
            List<DealPortfolioWithPerformanceSimulationDto> rows = wrapper == null ? null : wrapper.getList();
            if (rows != null && !rows.isEmpty()) {
                List<String> names = rows.stream()
                        .map(DealPortfolioWithPerformanceSimulationDto::getCompanyName)
                        .filter(n -> n != null && !n.isBlank()).map(String::trim).distinct().toList();
                put(facts, "Number of portfolio companies", String.valueOf(names.size()));
                // Full roster — joinCsv caps at 10, which would contradict the count above, so list all.
                put(facts, "Portfolio companies", joinAll(names));
                buildPortfolioSeries(rows, datasets);
            }
        } catch (Exception e) {
            log.debug("getFundPortfolio failed for {}: {}", fund, e.toString());
        }
        // NOTE: fund investors are intentionally NOT gathered here. The only path,
        // fundTool.getFundInvestors(fund), routes through getFundDetailsDto, which calls
        // resolveFundNames(null, ...) and dereferences that null response — so it NPEs for every
        // valid fund and always returns an empty list. Worse, the NPE is thrown inside the
        // @Transactional resolve and marks this gather transaction rollback-only. Calling it only
        // produced noise (a full stack trace) and a transaction rollback while never yielding data.
        // Re-enable once the agentic bug is fixed (or once a fund-id → IFundShareholdingService
        // path that bypasses getFundDetailsDto is wired into this layer).
        String fundCurrency = facts.get("Currency");
        // Grounded inputs for the derived capital multiples computed at the end of this method:
        // paid-in capital (sum of contributions), distributions to date, and residual FMV.
        double paidIn = 0, distributed = 0, fmv = 0;
        // Capital activity — capital calls & distributions, summed by category group IN CODE so the
        // figures are grounded (each appears verbatim in the facts).
        try {
            var wrapper = fundTool.getFundCapitalCallsAndDistributions(fund);
            List<CapitalCallAndDistDto> rows = wrapper == null ? null : wrapper.getList();
            if (rows != null && !rows.isEmpty()) {
                double contributions = 0, distributions = 0;
                for (CapitalCallAndDistDto r : rows) {
                    InvestorCashflowCategoryGroupEnum g = cashflowGroup(r);
                    if (g == InvestorCashflowCategoryGroupEnum.CONTRIBUTION) contributions += r.getAmount();
                    else if (g == InvestorCashflowCategoryGroupEnum.DISTRIBUTION) distributions += r.getAmount();
                }
                paidIn = Math.abs(contributions);
                distributed = Math.abs(distributions);
                put(facts, "Number of capital movements", String.valueOf(rows.size()));
                // Present magnitudes — distributions carry a negative sign convention in the data.
                put(facts, "Total capital called", formatMoney(paidIn == 0 ? null : paidIn, fundCurrency));
                put(facts, "Total distributed", formatMoney(distributed == 0 ? null : distributed, fundCurrency));
            }
        } catch (Exception e) {
            log.debug("getFundCapitalCallsAndDistributions failed for {}: {}", fund, e.toString());
        }
        try {
            var wrapper = fundTool.getFundDrawdownsDistributions(fund);
            var rows = wrapper == null ? null : wrapper.getList();
            if (rows != null && !rows.isEmpty()) {
                put(facts, "Number of drawdown notices", String.valueOf(rows.size()));
            }
        } catch (Exception e) {
            log.debug("getFundDrawdownsDistributions failed for {}: {}", fund, e.toString());
        }
        // Performance metrics — only surfaced when non-zero, so a fund with no valuations honestly
        // shows nothing (the section then says "not available") rather than fabricated zeros.
        try {
            var resp = fundTool.getFundMetrics(fund);
            List<EntityResponseModelDTO<?, FundCompaniesMetricsDto>> list =
                    resp == null ? null : (List<EntityResponseModelDTO<?, FundCompaniesMetricsDto>>) (List<?>) resp.getContent();
            if (list != null && !list.isEmpty() && list.get(0) != null) {
                FundCompaniesMetricsDto mx = list.get(0).getData();
                if (mx != null) {
                    put(facts, "Companies invested", mx.getCompaniesNumber() == 0 ? null : String.valueOf(mx.getCompaniesNumber()));
                    put(facts, "Companies exited", mx.getExitedNumber() == 0 ? null : String.valueOf(mx.getExitedNumber()));
                    // NOTE: mx.getTotalInvested() is deliberately NOT surfaced. The agent metric is
                    // unreliable at fund level — it returns a figure that contradicts the grounded
                    // capital facts (e.g. IPAE: this field yields TND 100K while committed is TND 90M
                    // and capital called TND 86M) and is denominated inconsistently with the per-deal
                    // EUR investment sizes shown in the holdings table. Deployed capital is already
                    // represented, grounded, by "Total capital called" (summed from cashflows in code),
                    // so presenting this contradictory value would only make the report incoherent.
                    put(facts, "Committed capital", formatMoney(zeroNull(mx.getCommitedCapital()), fundCurrency));
                    var sim = mx.getSimulation();
                    var pp = sim == null ? null : sim.getPortfolioPerformance();
                    if (pp != null) {
                        fmv = pp.getFmv();
                        put(facts, "Fair market value", formatMoney(zeroNull(pp.getFmv()), fundCurrency));
                        put(facts, "Realized proceeds", formatMoney(zeroNull(pp.getRealizedProceeds()), fundCurrency));
                        put(facts, "Dividends and interests",
                                formatMoney(zeroNull(pp.getDividendsAndInterests()), fundCurrency));
                        put(facts, "Capital gain", formatMoney(zeroNull(pp.getOverallCapitalGain()), fundCurrency));
                        put(facts, "Realized capital gain", formatMoney(zeroNull(pp.getCapitalGain()), fundCurrency));
                        put(facts, "Unrealized capital gain",
                                formatMoney(zeroNull(pp.getUnrealizedCapitalGain()), fundCurrency));
                        put(facts, "Cost multiple", multipleStr(pp.getOverallCostMultiple()));
                        put(facts, "Realized cost multiple", multipleStr(pp.getCostMultiple()));
                        put(facts, "Unrealized cost multiple", multipleStr(pp.getUnrealizedCostMultiple()));
                        put(facts, "Gross IRR", irrPct(pp.getOverallGrossIrr()));
                        put(facts, "Realized gross IRR", irrPct(pp.getGrossIrr()));
                        put(facts, "Unrealized gross IRR", irrPct(pp.getUnrealizedGrossIrr()));
                        put(facts, "Percent divested", percentOf(pp.getDivested()));
                        put(facts, "Percent held", percentOf(pp.getHeld()));
                        if (pp.getValuationMethod() != null) {
                            put(facts, "Valuation method", pp.getValuationMethod().getValue());
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.debug("getFundMetrics failed for {}: {}", fund, e.toString());
        }
        // Derived capital multiples — TVPI/DPI/RVPI are NOT stored by the system, so we compute them
        // here in code from grounded inputs (paid-in capital, distributions, residual FMV). The math
        // happens in code, never in the model, and each value is labelled "(derived)" for transparency.
        // DPI needs only paid-in + distributions; RVPI/TVPI additionally need a real FMV, so they are
        // omitted (rather than understated) when the fund has no valuations.
        if (paidIn > 0) {
            put(facts, "DPI (derived)", ratioX(distributed / paidIn));
            if (fmv > 0) {
                put(facts, "RVPI (derived)", ratioX(fmv / paidIn));
                put(facts, "TVPI (derived)", ratioX((distributed + fmv) / paidIn));
            }
        }
        log.info("Gathered fund snapshot for '{}': {} facts", fund, facts.size());
        return facts;
    }

    /** The category group (contribution/distribution/equalisation) of a cashflow row, or null. */
    private static InvestorCashflowCategoryGroupEnum cashflowGroup(CapitalCallAndDistDto r) {
        if (r == null || r.getTypeCashflow() == null || r.getTypeCashflow().getCategory() == null) return null;
        return r.getTypeCashflow().getCategory().getInvestorCashflowCategoryGroup();
    }

    /** null for a zero amount, else the boxed value — so {@link #formatMoney} drops empty metrics. */
    private static Double zeroNull(double v) {
        return v == 0d ? null : v;
    }

    /** A stored IRR (already a percentage figure, e.g. 18.4) as "18.4%"; null when zero/absent. */
    private static String irrPct(Double irr) {
        return irr == null || irr == 0d ? null : trimDecimal(irr) + "%";
    }

    /** Gathers a deal's profile (basics) plus its main-term narratives. */
    private Map<String, String> gatherDeal(String dealName) {
        Map<String, String> facts = new LinkedHashMap<>();
        dealName = canonicalizeDealName(dealName);
        try {
            var resp = dealTool.getDealDetails(dealName);
            List<DealDetailsModelDTO> list = resp == null ? null : resp.getContent();
            if (list != null && !list.isEmpty()) {
                DealDetailsModelDTO d = list.get(0);
                put(facts, "Deal name", firstNonBlank(d.getName(), dealName));
                put(facts, "Company name", d.getCompany());
                put(facts, "Fund", d.getFund());
                put(facts, "Operation type", d.getOperationType());
                put(facts, "Investment type", d.getInvestmentType());
                put(facts, "Total deal size", formatMoney(d.getTotalDealSize(), d.getCurrency()));
                put(facts, "Currency", d.getCurrency());
                put(facts, "Deal status", d.getDealStatus());
                put(facts, "Office", d.getOffice());
                addBeanFacts(facts, d);
            }
        } catch (Exception e) {
            log.debug("getDealDetails failed for {}: {}", dealName, e.toString());
        }
        facts.putAll(dealNarratives(dealName));
        put(facts, "Deal overseer", dealOverseer(dealName));
        log.info("Gathered deal snapshot for '{}': {} facts", dealName, facts.size());
        return facts;
    }

    /** Gathers an investor (LP) profile plus its portfolio-performance overview. */
    private Map<String, String> gatherInvestor(String investorName) {
        Map<String, String> facts = new LinkedHashMap<>();
        try {
            var resp = investorTool.getInvestorMain(investorName);
            List<InvestorMainModelDTO> list = resp == null ? null : resp.getContent();
            if (list != null && !list.isEmpty()) {
                InvestorMainModelDTO d = list.get(0);
                put(facts, "Investor name", firstNonBlank(d.getName(), investorName));
                put(facts, "Status", d.getStatus());
                put(facts, "Type", d.getInvestorType());
                put(facts, "Category", d.getInvestorCategory());
                put(facts, "AUM", formatMoney(d.getAum() == null ? null : d.getAum().doubleValue(), null));
                put(facts, "Establishment date", d.getEstablishmentDate());
                put(facts, "Website", d.getWebsite());
                put(facts, "Country", joinCsv(d.getCountries()));
                put(facts, "Placement agent", joinCsv(d.getPlacementAgent()));
                put(facts, "About", stripHtml(d.getAbout()));
                addBeanFacts(facts, d);
            }
        } catch (Exception e) {
            log.debug("getInvestorMain failed for {}: {}", investorName, e.toString());
        }
        try {
            var resp = investorTool.getInvestorOverview(investorName);
            var list = resp == null ? null : resp.getContent();
            if (list != null && !list.isEmpty() && list.get(0) != null) {
                InvestorOverviewModelDTO o = list.get(0).getData();
                if (o != null) {
                    put(facts, "Committed", formatMoney(o.getCommitted(), null));
                    put(facts, "Paid-in", formatMoney(o.getPaidIn(), null));
                    put(facts, "Distributed", formatMoney(o.getDistributed(), null));
                    put(facts, "FMV", formatMoney(o.getFmvRemaining(), null));
                    put(facts, "Total invested", formatMoney(o.getTotalInvested(), null));
                    put(facts, "Realized proceeds", formatMoney(o.getRealizedProceeds(), null));
                    put(facts, "Gross multiple", multipleStr(o.getOverallGrossMultiple()));
                    put(facts, "Capital gain", formatMoney(o.getOverallCapitalGain(), null));
                    put(facts, "Number of companies",
                            o.getNbOfCompanies() == 0d ? null : trimDecimal(o.getNbOfCompanies()));
                    addBeanFacts(facts, o);
                }
            }
        } catch (Exception e) {
            log.debug("getInvestorOverview failed for {}: {}", investorName, e.toString());
        }
        log.info("Gathered investor snapshot for '{}': {} facts", investorName, facts.size());
        return facts;
    }

    /** Gathers a summary of committee meetings matching the named committee/type. */
    private Map<String, String> gatherCommittee(String committee) {
        Map<String, String> facts = new LinkedHashMap<>();
        try {
            List<CommitteeMeetingMiniModelDTO> all = committeeTool.getAllCommitteeList();
            if (all != null && !all.isEmpty()) {
                String want = normKey(committee);
                List<CommitteeMeetingMiniModelDTO> matched = all.stream()
                        .filter(m -> want.isEmpty()
                                || normKey(m.getCommitteeType()).contains(want)
                                || normKey(m.getDealName()).contains(want)
                                || normKey(m.getFundName()).contains(want))
                        .toList();
                List<CommitteeMeetingMiniModelDTO> use = matched.isEmpty() ? all : matched;
                put(facts, "Committee", committee);
                put(facts, "Number of committee meetings", String.valueOf(use.size()));
                String lines = use.stream().limit(10)
                        .map(m -> {
                            String t = firstNonBlank(m.getCommitteeType(), "Meeting");
                            String d = m.getDate() == null || m.getDate().isBlank() ? "" : " — " + m.getDate();
                            String dl = m.getDealName() == null || m.getDealName().isBlank()
                                    ? "" : " (" + m.getDealName() + ")";
                            return t + d + dl;
                        })
                        .reduce((a, b) -> a + "\n" + b).orElse(null);
                put(facts, "Committee meetings", lines);
            }
        } catch (Exception e) {
            log.debug("getAllCommitteeList failed for {}: {}", committee, e.toString());
        }
        log.info("Gathered committee snapshot for '{}': {} facts", committee, facts.size());
        return facts;
    }

    /**
     * Gathers committee meetings LINKED to a report's fund and/or deal — for a governance section that
     * named no committee of its own. Unlike {@link #gatherCommittee}, this is STRICTLY scoped: a meeting
     * is kept only when its fund or deal matches, and an empty result is returned as-is (never the
     * fallback-to-all), so a fund with no committee meetings honestly yields nothing.
     */
    private Map<String, String> gatherCommitteeForScope(String fund, String deal) {
        Map<String, String> facts = new LinkedHashMap<>();
        String wantFund = normKey(fund), wantDeal = normKey(deal);
        if (wantFund.isEmpty() && wantDeal.isEmpty()) return facts;
        try {
            List<CommitteeMeetingMiniModelDTO> all = committeeTool.getAllCommitteeList();
            if (all == null || all.isEmpty()) return facts;
            List<CommitteeMeetingMiniModelDTO> matched = all.stream()
                    .filter(m -> scopeMatches(normKey(m.getFundName()), wantFund)
                            || scopeMatches(normKey(m.getDealName()), wantDeal))
                    .toList();
            if (matched.isEmpty()) return facts;   // no fund/deal-linked meetings → honest empty
            put(facts, "Number of committee meetings", String.valueOf(matched.size()));
            String lines = matched.stream().limit(10)
                    .map(m -> {
                        String t = firstNonBlank(m.getCommitteeType(), "Meeting");
                        String d = m.getDate() == null || m.getDate().isBlank() ? "" : " — " + m.getDate();
                        String dl = m.getDealName() == null || m.getDealName().isBlank()
                                ? "" : " (" + m.getDealName() + ")";
                        return t + d + dl;
                    })
                    .reduce((a, b) -> a + "\n" + b).orElse(null);
            put(facts, "Committee meetings", lines);
        } catch (Exception e) {
            log.debug("getAllCommitteeList (scoped) failed for fund={}, deal={}: {}", fund, deal, e.toString());
        }
        log.info("Gathered scoped committee snapshot (fund={}, deal={}): {} facts", fund, deal, facts.size());
        return facts;
    }

    /** A meeting's normalized fund/deal name matches the wanted scope key (either may contain the other,
     *  since deal names are canonicalized with a fund suffix and meeting names may be partial). */
    private static boolean scopeMatches(String meetingName, String want) {
        if (want.isEmpty() || meetingName.isEmpty()) return false;
        return meetingName.contains(want) || want.contains(meetingName);
    }

    // -------------------------------------------------------------------------
    // Chart datasets
    // -------------------------------------------------------------------------

    private List<DataPoint> gatherShareholding(String companyName) {
        List<DataPoint> points = new ArrayList<>();
        if (blank(companyName)) return points;
        try {
            com.africinvest.erp.domain.company.Company company =
                    companyRepository.findByName(companyName.trim()).stream()
                            .filter(c -> c.getShareholdings() != null && !c.getShareholdings().isEmpty())
                            .findFirst().orElse(null);
            if (company != null) {
                for (com.africinvest.erp.domain.shareholding.Shareholding sh : company.getShareholdings()) {
                    String name = sh.getShareholder() == null ? null : sh.getShareholder().getName();
                    Double hold = sh.getHold();
                    if (name != null && !name.isBlank() && hold != null && hold > 0) {
                        points.add(new DataPoint(name.trim(), hold));
                    }
                }
            }
        } catch (Exception e) {
            log.debug("Shareholding gather failed for {}: {}", companyName, e.toString());
        }
        log.info("Gathered {} shareholding data point(s) for company '{}'", points.size(), companyName);
        return points;
    }

    private void buildPortfolioSeries(List<DealPortfolioWithPerformanceSimulationDto> rows,
                                      Map<String, List<DataPoint>> datasets) {
        if (rows == null || rows.isEmpty()) return;
        putSeries(datasets, "Sector allocation", countBy(rows, this::gicsName));
        putSeries(datasets, "Country allocation", countBy(rows,
                r -> r.getCountry() == null ? null : firstNonBlank(r.getCountry().getName(), r.getCountry().getCountry())));
        List<DataPoint> byCompany = new ArrayList<>();
        List<DataPoint> byIrr = new ArrayList<>();
        for (DealPortfolioWithPerformanceSimulationDto r : rows) {
            String name = r.getCompanyName() == null ? null : r.getCompanyName().trim();
            if (name == null || name.isBlank()) continue;
            Double size = investmentSizeOf(r);
            if (size != null && size > 0) byCompany.add(new DataPoint(name, size));
            var sim = r.getPortfolioSimulation();
            Double irr = sim == null ? null : sim.getOverallGrossIrr();
            if (irr != null && irr != 0d) byIrr.add(new DataPoint(name, irr));
        }
        putSeries(datasets, "Investment by company", byCompany);
        // Top performers by gross IRR — highest first, capped so the chart stays legible.
        byIrr.sort((a, b) -> Double.compare(b.value(), a.value()));
        putSeries(datasets, "Top performers by gross IRR (%)",
                byIrr.size() > 8 ? new ArrayList<>(byIrr.subList(0, 8)) : byIrr);
        // Deal maturity — number of holdings entered per vintage year.
        putSeries(datasets, "Investments by vintage year", countBy(rows, r -> {
            var sim = r.getPortfolioSimulation();
            return sim == null ? null : epochYear(sim.getFirstInvestmentDate());
        }));
    }

    private List<DataPoint> countBy(List<DealPortfolioWithPerformanceSimulationDto> rows,
                                    Function<DealPortfolioWithPerformanceSimulationDto, String> keyFn) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (DealPortfolioWithPerformanceSimulationDto r : rows) {
            String k = keyFn.apply(r);
            if (k == null || k.isBlank()) continue;
            counts.merge(k.trim(), 1, Integer::sum);
        }
        List<DataPoint> out = new ArrayList<>();
        counts.forEach((k, v) -> out.add(new DataPoint(k, v)));
        return out;
    }

    private void putSeries(Map<String, List<DataPoint>> datasets, String name, List<DataPoint> series) {
        if (series != null && series.size() >= 2) datasets.put(name, series);
    }

    private Double investmentSizeOf(DealPortfolioWithPerformanceSimulationDto row) {
        if (row.getInvestmentEntities() == null || row.getInvestmentEntities().getFirstInvestment() == null) {
            return null;
        }
        return row.getInvestmentEntities().getFirstInvestment().getInvestmentSize();
    }

    // -------------------------------------------------------------------------
    // Generic fact sweep
    // -------------------------------------------------------------------------

    private void addBeanFacts(Map<String, String> facts, Object bean) {
        if (bean == null) return;
        for (java.lang.reflect.Method m : bean.getClass().getMethods()) {
            if (m.getParameterCount() != 0 || m.getDeclaringClass() == Object.class) continue;
            String name = m.getName();
            if (!name.startsWith("get") || name.length() <= 3) continue;
            String prop = name.substring(3);
            if (TECHNICAL_FIELD.matcher(prop).find()) continue;
            Object v;
            try {
                v = m.invoke(bean);
            } catch (Exception e) {
                continue;
            }
            String text = scalarText(v);
            if (text == null || text.isBlank()) continue;
            String key = humanizeFieldName(prop);
            if (!hasKeyNorm(facts, key)) facts.put(key, text.trim());
        }
    }

    private String scalarText(Object v) {
        if (v instanceof String s) {
            String out = stripHtml(s);
            if (out != null && out.matches("[A-Z0-9_]+") && (out.contains("_") || out.length() >= 6)) {
                out = humanizeEnum(out);
            }
            return out;
        }
        if (v instanceof Number n) {
            double d = n.doubleValue();
            return d == 0d ? null : trimDecimal(d);
        }
        if (v instanceof Enum<?> e) return humanizeEnum(e.name());
        if (v instanceof java.util.Date d) return fmtDate(d);
        if (v instanceof java.util.Collection<?> c) {
            List<String> items = c.stream()
                    .filter(o -> o instanceof String).map(o -> (String) o).toList();
            return items.isEmpty() ? null : joinCsv(items);
        }
        return null;
    }

    private static String humanizeFieldName(String prop) {
        String spaced = prop
                .replaceAll("(?<=[a-z0-9])(?=[A-Z])", " ")
                .replaceAll("(?<=[A-Z])(?=[A-Z][a-z])", " ")
                .toLowerCase();
        return Character.toUpperCase(spaced.charAt(0)) + spaced.substring(1);
    }

    private static boolean hasKeyNorm(Map<String, String> facts, String key) {
        String want = normKey(key);
        return facts.keySet().stream().anyMatch(k -> normKey(k).equals(want));
    }

    // -------------------------------------------------------------------------
    // Deal / company resolution helpers
    // -------------------------------------------------------------------------

    private String[] resolveActions(String dealName) {
        if (dealName == null) return new String[]{null, null};
        try {
            List<ESGActionPlanDto> plans = portfolioService.getPortfolioDealValueCreationPlan(dealName, null);
            if (plans == null || plans.isEmpty()) return new String[]{null, null};
            List<String> done = new ArrayList<>();
            List<String> wip = new ArrayList<>();
            for (ESGActionPlanDto p : plans) {
                String label = stripHtml(firstNonBlank(p.getDeliverable(), p.getCorrectiveAction()));
                if (label == null || label.isBlank()) continue;
                (p.getRealEndDate() != null ? done : wip).add(label);
            }
            return new String[]{joinList(done), joinList(wip)};
        } catch (Exception e) {
            log.debug("Action plans failed for {}: {}", dealName, e.toString());
            return new String[]{null, null};
        }
    }

    private Map<String, String> dealNarratives(String dealName) {
        Map<String, String> n = new LinkedHashMap<>();
        if (dealName == null) return n;
        try {
            Deal deal = portfolioService.resolvePortfolioDealByName(dealName);
            if (deal == null) {
                log.info("Deal narratives: resolvePortfolioDealByName('{}') found no deal — blanks mean lookup miss",
                        dealName);
                return n;
            }
            put(n, "Investment thesis", stripHtml(deal.getInvestmentThesis()));
            put(n, "I&P value add", stripHtml(deal.getImpactThesis()));
            put(n, "Use of funds", stripHtml(deal.getUseOfFunds()));
            put(n, "Identified risks", stripHtml(deal.getIdentifiedRisk()));
            put(n, "Sought transaction", stripHtml(deal.getSoughtTransaction()));
            // Quest has no dedicated "growth strategy" field; the sought-transaction text (the growth/
            // investment thesis — e.g. "minority growth-equity investment to fund regional expansion…")
            // is its closest recorded equivalent, so expose it under that alias too. A "Growth strategy"
            // template box then resolves by exact-label match to real data instead of coming up blank.
            put(n, "Growth strategy", stripHtml(deal.getSoughtTransaction()));
            put(n, "KPIs", stripHtml(deal.getKpis()));
            put(n, "Officers and directors", stripHtml(deal.getOfficersAndDirectorsInfo()));
            put(n, "Reporting period comments", stripHtml(deal.getComments()));
        } catch (Exception e) {
            log.debug("Deal narrative resolution failed for {}: {}", dealName, e.toString());
        }
        return n;
    }

    private String dealOverseer(String dealName) {
        if (dealName == null) return null;
        try {
            List<TeamMemberModelDTO> team = portfolioService.getPortfolioDealTeam(dealName);
            if (team == null || team.isEmpty()) return null;
            List<String> leads = team.stream().filter(TeamMemberModelDTO::isInvestmentTeamMember)
                    .map(ReportDataGatherServiceImpl::memberName)
                    .filter(s -> s != null && !s.isBlank()).distinct().toList();
            if (leads.isEmpty()) {
                leads = team.stream().map(ReportDataGatherServiceImpl::memberName)
                        .filter(s -> s != null && !s.isBlank()).distinct().toList();
            }
            return joinCsv(leads);
        } catch (Exception e) {
            log.debug("Deal team failed for {}: {}", dealName, e.toString());
            return null;
        }
    }

    private String companyCountry(String companyName) {
        if (blank(companyName)) return null;
        try {
            var location = companyRepository.findByName(companyName.trim()).stream()
                    .filter(c -> c.getFullAddress() != null && c.getFullAddress().getCountry() != null)
                    .map(c -> c.getFullAddress().getCountry())
                    .findFirst().orElse(null);
            if (location == null) return null;
            if (location instanceof com.africinvest.erp.domain.parameter.Country c && !blank(c.getName())) {
                return c.getName();
            }
            if (!blank(location.getGenericName())) return location.getGenericName();
            if (location.getId() == null) return null;
            return countryRepository.findById(location.getId())
                    .map(com.africinvest.erp.domain.parameter.Country::getName)
                    .filter(n -> !n.isBlank())
                    .orElse(null);
        } catch (Exception e) {
            log.debug("Company country lookup failed for {}: {}", companyName, e.toString());
            return null;
        }
    }

    private String companyBusinessDescription(String companyName) {
        if (blank(companyName)) return null;
        try {
            return companyRepository.findByName(companyName.trim()).stream()
                    .map(c -> stripHtml(c.getBusinessDescription()))
                    .filter(s -> s != null && !s.isBlank())
                    .findFirst().orElse(null);
        } catch (Exception e) {
            log.debug("Company business-description lookup failed for {}: {}", companyName, e.toString());
            return null;
        }
    }

    private String firstDealName(String company) {
        if (company == null || company.isBlank()) return null;
        ExplainableModelResponse<List<String>> resp = portfolioTool.getPortfolioDealNames();
        List<String> names = resp == null ? null : resp.getContent();
        if (names == null || names.isEmpty()) return null;

        String target = normKey(company);
        List<String> candidates = names.stream()
                .filter(n -> n != null && !n.isBlank())
                .toList();

        return candidates.stream()
                .filter(n -> normKey(n.split("[_\\s]", 2)[0]).equals(target))
                .findFirst()
                .or(() -> candidates.stream()
                        .filter(n -> normKey(n).contains(target))
                        .findFirst())
                .orElse(null);
    }

    private String canonicalizeDealName(String modelName) {
        if (blank(modelName)) return modelName;
        try {
            ExplainableModelResponse<List<String>> resp = portfolioTool.getPortfolioDealNames();
            List<String> names = resp == null ? null : resp.getContent();
            if (names != null) {
                String want = normKey(modelName);
                if (!want.isEmpty()) {
                    for (String n : names) {
                        if (n != null && normKey(n).equals(want)) return n;
                    }
                    for (String n : names) {
                        if (n != null && normKey(n).contains(want)) return n;
                    }
                }
            }
        } catch (Exception e) {
            log.debug("Deal-name canonicalization failed for {}: {}", modelName, e.toString());
        }
        return modelName;
    }

    private String dealNameByConvention(String company, String fund) {
        if (blank(company)) return null;
        List<String> candidates = new ArrayList<>();
        if (!blank(fund)) candidates.add(company.trim() + "_" + fund.trim());
        candidates.add(company.trim());
        for (String candidate : candidates) {
            try {
                if (portfolioService.resolvePortfolioDealByName(candidate) != null) {
                    log.info("Deal name resolved by convention: '{}'", candidate);
                    return candidate;
                }
            } catch (Exception e) {
                log.debug("Deal-name fallback failed for {}: {}", candidate, e.toString());
            }
        }
        return null;
    }

    private String canonicalDealName(Long dealId) {
        if (dealId == null) return null;
        try {
            return dealRepository.findById(dealId)
                    .map(Deal::getDealName)
                    .filter(s -> s != null && !s.isBlank())
                    .orElse(null);
        } catch (Exception e) {
            log.debug("Canonical deal name lookup failed for id {}: {}", dealId, e.toString());
            return null;
        }
    }

    /** The deal's authoritative stored ownership %, formatted (e.g. "35%"); null when absent or zero. */
    private String dealHeldPercent(Long dealId) {
        if (dealId == null) return null;
        try {
            Double held = dealRepository.findById(dealId).map(Deal::getHeld).orElse(null);
            return held == null ? null : percentOf(held.floatValue());
        } catch (Exception e) {
            log.debug("Deal held lookup failed for id {}: {}", dealId, e.toString());
            return null;
        }
    }

    private DealPortfolioWithPerformanceSimulationDto portfolioRow(String fund, String company) {
        if (fund == null || fund.isBlank() || company == null || company.isBlank()) return null;
        String target = company.trim().toLowerCase();
        try {
            var wrapper = fundTool.getFundPortfolio(fund);
            List<DealPortfolioWithPerformanceSimulationDto> rows = wrapper == null ? null : wrapper.getList();
            if (rows == null) return null;
            for (DealPortfolioWithPerformanceSimulationDto r : rows) {
                if (r.getCompanyName() != null && r.getCompanyName().trim().equalsIgnoreCase(target)) return r;
            }
            for (DealPortfolioWithPerformanceSimulationDto r : rows) {
                if (r.getCompanyName() != null && r.getCompanyName().toLowerCase().contains(target)) return r;
            }
        } catch (Exception e) {
            log.debug("getFundPortfolio failed for {}: {}", fund, e.toString());
        }
        return null;
    }

    // -------------------------------------------------------------------------
    // Pure helpers (formatting / extraction)
    // -------------------------------------------------------------------------

    private static void put(Map<String, String> facts, String label, String value) {
        if (value != null && !value.isBlank()) facts.put(label, value.trim());
    }

    private static String multipleStr(float m) {
        return m == 0f ? null : trimDecimal(m) + "x";
    }

    /** A grounded, code-computed capital multiple (e.g. 0.116 -> "0.12x"); null when zero/undefined. */
    private static String ratioX(double v) {
        if (Double.isNaN(v) || Double.isInfinite(v) || v == 0d) return null;
        return String.format(java.util.Locale.US, "%.2f", v) + "x";
    }

    private static String fmtDate(java.util.Date d) {
        return d == null ? null : new java.text.SimpleDateFormat("dd/MM/yyyy").format(d);
    }

    private static String yearOfDate(java.util.Date d) {
        return d == null ? null : new java.text.SimpleDateFormat("yyyy").format(d);
    }

    private String formatMoney(Double size, String currency) {
        if (size == null || size == 0d) return null;
        double a = Math.abs(size);
        String num = a >= 1_000_000 ? trimDecimal(size / 1_000_000) + "M"
                : a >= 1_000 ? trimDecimal(size / 1_000) + "K"
                : trimDecimal(size);
        return (currency != null && !currency.isBlank() ? currency + " " : "") + num;
    }

    private static String joinCsv(java.util.Collection<String> items) {
        if (items == null) return null;
        return items.stream().filter(s -> s != null && !s.isBlank()).map(String::trim)
                .distinct().limit(10).reduce((a, b) -> a + ", " + b).orElse(null);
    }

    /** Like {@link #joinCsv} but with no item cap — for lists whose count is reported alongside. */
    private static String joinAll(java.util.Collection<String> items) {
        if (items == null) return null;
        return items.stream().filter(s -> s != null && !s.isBlank()).map(String::trim)
                .distinct().reduce((a, b) -> a + ", " + b).orElse(null);
    }

    private static String normKey(String s) {
        if (s == null) return "";
        return s.toLowerCase().replace("&amp;", "&").replaceAll("[^a-z0-9]", "");
    }

    private String gicsName(DealPortfolioWithPerformanceSimulationDto row) {
        var list = row.getCompanySectors() != null ? row.getCompanySectors() : row.getSectors();
        if (list == null) return null;
        return list.stream().filter(Objects::nonNull)
                .map(g -> g.getName()).filter(s -> s != null && !s.isBlank())
                .findFirst().orElse(null);
    }

    private String currencyOf(DealPortfolioWithPerformanceSimulationDto row) {
        if (row.getLocalCurrency() != null && row.getLocalCurrency().getName() != null) {
            return row.getLocalCurrency().getName();
        }
        if (row.getForeignCurrency() != null && row.getForeignCurrency().getName() != null) {
            return row.getForeignCurrency().getName();
        }
        return null;
    }

    private String totalInvestmentOf(DealPortfolioWithPerformanceSimulationDto row, String currency) {
        if (row.getInvestmentEntities() == null || row.getInvestmentEntities().getFirstInvestment() == null) {
            return null;
        }
        return formatExact(row.getInvestmentEntities().getFirstInvestment().getInvestmentSize(), currency);
    }

    private static String formatExact(Double amount, String currency) {
        if (amount == null || amount == 0d) return null;
        String num = java.text.NumberFormat.getIntegerInstance(java.util.Locale.US).format(Math.round(amount));
        return (currency != null && !currency.isBlank() ? currency + " " : "") + num;
    }

    private static String epochDate(Long epochMillis) {
        if (epochMillis == null) return null;
        return java.time.Instant.ofEpochMilli(epochMillis).atZone(java.time.ZoneOffset.UTC)
                .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    private static String epochYear(Long epochMillis) {
        if (epochMillis == null) return null;
        return String.valueOf(java.time.Instant.ofEpochMilli(epochMillis)
                .atZone(java.time.ZoneOffset.UTC).getYear());
    }

    private static String trimDecimal(double v) {
        String s = String.format(java.util.Locale.US, "%.1f", v);
        return s.endsWith(".0") ? s.substring(0, s.length() - 2) : s;
    }

    private static String stripHtml(String s) {
        if (s == null) return null;
        String out = s.replaceAll("<[^>]+>", " ");
        out = decodeEntities(out);                       // é, ', & … decoded, not blanked
        out = out.replaceAll("&[a-zA-Z]+;", " ");        // drop any remaining unknown named entities
        out = out.replaceAll("\\s+", " ").trim();
        return out.isEmpty() ? null : out;
    }

    /** Common named HTML entities → their characters (numeric ones handled in {@link #decodeEntities}). */
    private static final Map<String, String> HTML_ENTITIES = Map.ofEntries(
            Map.entry("&amp;", "&"), Map.entry("&lt;", "<"), Map.entry("&gt;", ">"),
            Map.entry("&quot;", "\""), Map.entry("&apos;", "'"), Map.entry("&nbsp;", " "),
            Map.entry("&eacute;", "é"), Map.entry("&egrave;", "è"), Map.entry("&ecirc;", "ê"),
            Map.entry("&euml;", "ë"), Map.entry("&agrave;", "à"), Map.entry("&acirc;", "â"),
            Map.entry("&ccedil;", "ç"), Map.entry("&icirc;", "î"), Map.entry("&iuml;", "ï"),
            Map.entry("&ocirc;", "ô"), Map.entry("&ouml;", "ö"), Map.entry("&ugrave;", "ù"),
            Map.entry("&ucirc;", "û"), Map.entry("&uuml;", "ü"), Map.entry("&ntilde;", "ñ"),
            Map.entry("&Eacute;", "É"), Map.entry("&Egrave;", "È"), Map.entry("&Agrave;", "À"));

    /** Decodes named and numeric (decimal/hex) HTML entities so accented text reads correctly. */
    private static String decodeEntities(String s) {
        if (s == null || s.indexOf('&') < 0) return s;
        String out = s;
        for (Map.Entry<String, String> e : HTML_ENTITIES.entrySet()) {
            if (out.contains(e.getKey())) out = out.replace(e.getKey(), e.getValue());
        }
        out = replaceNumericEntities(out, Pattern.compile("&#(\\d+);"), 10);
        out = replaceNumericEntities(out, Pattern.compile("&#[xX]([0-9a-fA-F]+);"), 16);
        return out;
    }

    private static String replaceNumericEntities(String s, Pattern p, int radix) {
        Matcher m = p.matcher(s);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            try {
                m.appendReplacement(sb, Matcher.quoteReplacement(
                        String.valueOf((char) Integer.parseInt(m.group(1), radix))));
            } catch (NumberFormatException e) {
                m.appendReplacement(sb, Matcher.quoteReplacement(m.group()));
            }
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private String ownersOf(CompanyAgentDto dto) {
        if (dto.getCompanyOwners() == null) return null;
        String joined = dto.getCompanyOwners().stream()
                .map(CompanyAgentOwnerInfo::getName)
                .filter(s -> s != null && !s.isBlank())
                .map(String::trim)
                .distinct()
                .reduce((a, b) -> a + ", " + b).orElse(null);
        return joined == null || joined.isBlank() ? null : joined;
    }

    private String sectorOf(CompanyAgentDto dto) {
        if (dto.getCompanySector() == null) return null;
        return dto.getCompanySector().stream()
                .map(CompanyAgentSectorInfo::getName)
                .filter(s -> s != null && !s.isBlank())
                .findFirst().orElse(null);
    }

    private String yearOf(String dateOfStart) {
        if (dateOfStart == null) return null;
        Matcher m = YEAR_PATTERN.matcher(dateOfStart);
        return m.find() ? m.group() : null;
    }

    private static String humanizeEnum(String s) {
        if (s == null || s.isBlank() || !s.matches("[A-Z0-9_]+")) return s;
        String words = s.replace('_', ' ').toLowerCase();
        return Character.toUpperCase(words.charAt(0)) + words.substring(1);
    }

    private static String memberName(TeamMemberModelDTO m) {
        return ((m.getFirstname() == null ? "" : m.getFirstname()) + " "
                + (m.getLastname() == null ? "" : m.getLastname())).trim();
    }

    private static String percentOf(float held) {
        if (held == 0f) return null;
        return trimDecimal(held) + "%";
    }

    private static <T> T firstContent(ExplainableModelResponse<List<T>> resp) {
        if (resp == null || resp.getContent() == null || resp.getContent().isEmpty()) return null;
        return resp.getContent().get(0);
    }

    private static String joinList(List<String> items) {
        if (items.isEmpty()) return null;
        return items.stream().limit(6).reduce((a, b) -> a + "\n" + b).orElse(null);
    }

    private static String firstNonBlank(String a, String b) {
        return a != null && !a.isBlank() ? a : b;
    }

    private static boolean blank(String s) {
        return s == null || s.isBlank();
    }

    private String firstFund(ExtractedEntities extracted) {
        List<String> funds = extracted == null ? null : extracted.funds();
        return funds == null || funds.isEmpty() ? null : funds.get(0);
    }
}
