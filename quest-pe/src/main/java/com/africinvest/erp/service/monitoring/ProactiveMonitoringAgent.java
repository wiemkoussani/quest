package com.africinvest.erp.service.monitoring;

import com.africinvest.erp.agentic.model.news.ArticleResultDTO;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.monitoring.MonitoringRunState;
import com.africinvest.erp.repository.monitoring.MonitoringRunStateRepository;
import com.africinvest.erp.service.portfolio.IPortfolioService;
import com.africinvest.erp.service.scraper.NewsScrapingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Nightly gatekeeper — sweeps all active portfolio deals and triggers
 * MonitoringAgentService for any deal whose new news or changed financial snapshot
 * is worth analysing.
 *
 * <p>Two-layer gate:
 * <ol>
 *   <li>deterministic delta check — new articles / snapshot diff. Free (DB reads + scrape,
 *       no LLM), and unavoidable: it is what produces the change the next layer judges.</li>
 *   <li>{@link AnalysisDecisionService} — a single, cheap classification call that decides
 *       whether that delta is worth analysing, filtering out reprints, promo mentions and
 *       rounding-level ticks.</li>
 * </ol>
 * The expensive multi-agent pipeline only fires when both layers agree. On-demand analyst
 * reports go through MonitoringController and are not gated at all.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProactiveMonitoringAgent {

    private static final int LOOKBACK_DAYS = 90;

    @Value("${monitoring.proactive.enabled:true}")
    private boolean enabled;

    private final IPortfolioService            portfolioService;
    private final NewsScrapingService          newsScrapingService;
    private final AgentFinancialSnapshotService financialSnapshotService;
    private final MonitoringRunStateRepository runStateRepo;
    private final MonitoringAgentService       monitoringAgentService;
    private final AnalysisDecisionService      analysisDecisionService;

    @Scheduled(cron = "${cron.monitoring.nightly:0 0 0 * * *}")
    public void runNightlySweep() {
        if (!enabled) {
            log.info("[ProactiveMonitoring] disabled — skipping sweep");
            return;
        }

        log.info("[ProactiveMonitoring] nightly sweep START");

        List<String> dealNames = portfolioService.getAllPortfolioDealNamesSystemWide();
        log.info("[ProactiveMonitoring] found {} active portfolio deals", dealNames.size());

        int triggered = 0, skipped = 0;

        for (String dealName : dealNames) {
            try {
                Deal deal = portfolioService.resolvePortfolioDealByName(dealName);
                if (deal == null) {
                    log.warn("[ProactiveMonitoring] Could not resolve deal for name={}", dealName);
                    continue;
                }
                boolean ran = processDeal(deal);
                if (ran) triggered++; else skipped++;
            } catch (Exception e) {
                log.error("[ProactiveMonitoring] deal={} FAILED — {}", dealName, e.getMessage(), e);
            }
        }

        log.info("[ProactiveMonitoring] sweep COMPLETE — triggered={} skipped={}", triggered, skipped);
    }

    private boolean processDeal(Deal deal) {
        // Deal name carries fund/investment-entity suffixes (e.g. "Acme_FundI") and is used
        // for internal tracking (run state, logs). News scraping needs the plain company name.
        String dealName    = deal.getDealName();
        String companyName = deal.getCompany() != null ? deal.getCompany().getName() : dealName;
        Long   dealId      = deal.getId();

        MonitoringRunState state = runStateRepo.findByDealId(dealId).orElseGet(() -> {
            MonitoringRunState s = new MonitoringRunState();
            s.setDealId(dealId);
            s.setCompanyName(dealName);
            return s;
        });

        // ── Trigger (a): articles not yet seen by a successful run ────────────
        // The scrape persists into the DB; querying by createdAt > lastRunAt also
        // recovers articles a previous FAILED run scraped but never analyzed
        // (lastRunAt only advances after a successful run).
        List<ArticleResultDTO> scraped = newsScrapingService.scrapeAndGetNewArticles(companyName, LOOKBACK_DAYS);
        List<ArticleResultDTO> newArticles = state.getLastRunAt() != null
                ? newsScrapingService.getArticlesCreatedSince(companyName, state.getLastRunAt())
                : scraped;

        // ── Trigger (b): snapshot change ──────────────────────────────────────
        Long   companyId       = financialSnapshotService.resolveCompanyId(deal);
        String currentSnapshot = financialSnapshotService.build(deal, companyId);
        List<SnapshotChange> snapshotChanges = SnapshotDiff.diff(state.getLastSnapshotText(), currentSnapshot);

        boolean changed = !newArticles.isEmpty() || !snapshotChanges.isEmpty();

        log.info("[ProactiveMonitoring] deal={} newArticles={} snapshotChanges={} → {}",
                dealName, newArticles.size(), snapshotChanges.size(), changed ? "DELTA" : "no delta");

        // ── Layer 2: is the delta worth the pipeline? ─────────────────────────
        // Only consulted when layer 1 found something — no delta means nothing to check.
        boolean worthAnalyzing = false;
        if (changed) {
            AnalysisDecision decision = analysisDecisionService.classify(dealName, companyName, newArticles, snapshotChanges);
            worthAnalyzing = decision.shouldAnalyze();
            log.info("[ProactiveMonitoring] deal={} decision={} — {}",
                    dealName, worthAnalyzing ? "ANALYZE" : "SKIP", decision.reason());
        }

        if (worthAnalyzing) {
            MonitoringTrigger trigger = new MonitoringTrigger(newArticles, snapshotChanges, currentSnapshot);
            // Throws on unexpected failure — the baseline below is then never
            // advanced, so the same triggers fire again on the next sweep.
            MonitoringAnalysisReport report = monitoringAgentService.run(deal, trigger);
            if (report == null || report.analysis() == null) {
                log.warn("[ProactiveMonitoring] deal={} pipeline produced no analysis — keeping baseline so the next sweep retries", dealName);
                return true;
            }
        }

        // Advanced on a SKIP too: the change was judged not worth analysing, so re-checking
        // it every night would just repeat the same call for the same answer.
        advanceBaseline(dealId, state, currentSnapshot);
        return worthAnalyzing;
    }

    /** Advance the diff baseline — only reached after a successful run or a clean skip. */
    private void advanceBaseline(Long dealId, MonitoringRunState state, String currentSnapshot) {
        // Re-read: notification routing may have saved fingerprints on this row meanwhile.
        MonitoringRunState fresh = runStateRepo.findByDealId(dealId).orElse(state);
        fresh.setLastRunAt(LocalDateTime.now());
        // A failed snapshot build must not clobber a real baseline — every field would
        // falsely diff as ADDED once the data source recovers.
        if (!FinancialSnapshotService.NO_DATA.equals(currentSnapshot) || fresh.getLastSnapshotText() == null) {
            fresh.setLastSnapshotText(currentSnapshot);
        }
        runStateRepo.save(fresh);
    }
}
