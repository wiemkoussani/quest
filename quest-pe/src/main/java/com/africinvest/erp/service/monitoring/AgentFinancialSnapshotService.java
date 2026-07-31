package com.africinvest.erp.service.monitoring;

import com.africinvest.erp.agentic.model.deal.FicheESGModelDTO;
import com.africinvest.erp.agentic.model.portfolio.*;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.dto.deal.DealMetrics;
import com.africinvest.erp.dto.esg.ESGActionPlanDto;
import com.africinvest.erp.service.Deliverables.IDealMetricsService;
import com.africinvest.erp.service.dealAndCompany.ICompanyDealService;
import com.africinvest.erp.service.portfolio.IPortfolioService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Financial snapshot builder for {@link ProactiveMonitoringAgent} only.
 *
 * Kept separate from {@link FinancialSnapshotService} (used by the on-demand
 * {@code /intelligence-monitoring} endpoint) rather than modified in place: the nightly sweep
 * runs with no HTTP session, so it cannot go through {@code PortfolioToolImpl} the way the
 * on-demand path does — several of its methods depend on a session-scoped bean to resolve
 * access rights, which has no meaning for a background job that must see the whole portfolio.
 * This class calls {@link IPortfolioService} directly (including two dedicated session-free
 * variants, {@code getPortfolioPerformanceKpisSystemWide} and
 * {@code getPortfolioDealValueCreationPlanSystemWide}), producing the same output format via
 * the same {@link FinancialContextBuilder}.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AgentFinancialSnapshotService {

    private final IPortfolioService portfolioService;
    private final ICompanyDealService companyDealService;
    private final IDealMetricsService dealMetricsService;

    public String build(Deal deal, Long companyId) {
        try {
            String shortName = deal.getDealShortName();
            String dealName  = deal.getDealName();
            log.info("[ProactiveMonitoring] SNAPSHOT — deal id={} shortName={} name={} companyId={}",
                    deal.getId(), shortName, dealName, companyId);

            List<PortfolioPerformanceMetricsDto> kpis         = fetchKpis(deal);
            PortfolioPositionSlimDto             position      = fetchPosition(shortName);
            List<PortfolioTransactionSlimDto>    transactions  = fetchTransactions(shortName);
            List<PortfolioLoanSlimDto>           loans         = fetchLoans(shortName);
            List<PortfolioTransactionSlimDto>    valuations    = fetchValuations(shortName);
            FicheESGModelDTO                     esg           = fetchEsg(shortName);
            List<ESGActionPlanDto>               vcp           = fetchVcp(deal);
            DealMetrics finMetrics  = companyId != null ? fetchDealMetrics(companyId, deal.getId(), "Financial")         : null;
            DealMetrics opMetrics   = companyId != null ? fetchDealMetrics(companyId, deal.getId(), "Operating Metrics") : null;
            DealMetrics riskMetrics = companyId != null ? fetchDealMetrics(companyId, deal.getId(), "Risk")              : null;

            log.info("[ProactiveMonitoring] SNAPSHOT — KPIs={} position={} transactions={} loans={} valuations={} ESG={} VCP={} Financial={} Operating={} Risk={}",
                    size(kpis), position != null ? "yes" : "no", size(transactions), size(loans), size(valuations),
                    esg != null ? "yes" : "no", size(vcp),
                    countMetrics(finMetrics), countMetrics(opMetrics), countMetrics(riskMetrics));

            String currency = deal.getCurrency() != null ? deal.getCurrency().getName() : null;
            String context  = FinancialContextBuilder.buildContext(
                    dealName, kpis, position, loans, transactions, valuations,
                    finMetrics, opMetrics, riskMetrics, esg, vcp, currency);

            log.info("[ProactiveMonitoring] SNAPSHOT DONE — deal={} chars={}", dealName, context.length());
            return context;

        } catch (Exception e) {
            log.warn("[ProactiveMonitoring] SNAPSHOT FAILED for deal id={} — {}", deal.getId(), e.getMessage(), e);
            return FinancialSnapshotService.NO_DATA;
        }
    }

    public Long resolveCompanyId(Deal deal) {
        try {
            var dto = companyDealService.getDealCompanyNameDto(deal.getId());
            if (dto != null) return dto.getId();
        } catch (Exception e) {
            log.warn("[ProactiveMonitoring] Could not resolve company for deal id={} — {}", deal.getId(), e.getMessage());
        }
        return null;
    }

    // ── Individual fetchers ───────────────────────────────────────────────────

    private List<PortfolioPerformanceMetricsDto> fetchKpis(Deal deal) {
        try {
            List<PortfolioPerformanceMetricsDto> kpis = portfolioService.getPortfolioPerformanceKpisSystemWide(deal);
            if (kpis == null || kpis.isEmpty()) { log.info("[ProactiveMonitoring] SNAPSHOT   KPIs — empty"); return kpis; }
            var k = kpis.get(0);
            log.info("[ProactiveMonitoring] SNAPSHOT   KPIs — IRR={} MoM={} FMV={}",
                    formatPct(k.getIrrOverall()), formatX(k.getMomOverall()), formatUsd(k.getFmv()));
            return kpis;
        } catch (Exception e) { log.warn("[ProactiveMonitoring] SNAPSHOT   KPIs — error: {}", e.getMessage()); return null; }
    }

    private PortfolioPositionSlimDto fetchPosition(String shortName) {
        try {
            PortfolioPositionSlimDto p = portfolioService.getDealPortfolioPosition(shortName);
            if (p == null) log.info("[ProactiveMonitoring] SNAPSHOT   position — null");
            else log.info("[ProactiveMonitoring] SNAPSHOT   position — subscribed={}", formatUsd(p.getTotalValueOfSharesSubscribed()));
            return p;
        } catch (Exception e) { log.warn("[ProactiveMonitoring] SNAPSHOT   position — error: {}", e.getMessage()); return null; }
    }

    private List<PortfolioTransactionSlimDto> fetchTransactions(String shortName) {
        try {
            List<PortfolioTransactionSlimDto> txs = portfolioService.getDealPortfolioTransactions(shortName);
            if (txs == null || txs.isEmpty()) log.info("[ProactiveMonitoring] SNAPSHOT   transactions — empty");
            else log.info("[ProactiveMonitoring] SNAPSHOT   transactions — count={}", txs.size());
            return txs;
        } catch (Exception e) { log.warn("[ProactiveMonitoring] SNAPSHOT   transactions — error: {}", e.getMessage()); return null; }
    }

    private List<PortfolioLoanSlimDto> fetchLoans(String shortName) {
        try {
            List<PortfolioLoanSlimDto> loans = portfolioService.getDealPortfolioLoans(shortName);
            if (loans == null || loans.isEmpty()) log.info("[ProactiveMonitoring] SNAPSHOT   loans — empty");
            else log.info("[ProactiveMonitoring] SNAPSHOT   loans — count={}", loans.size());
            return loans;
        } catch (Exception e) { log.warn("[ProactiveMonitoring] SNAPSHOT   loans — error: {}", e.getMessage()); return null; }
    }

    private List<PortfolioTransactionSlimDto> fetchValuations(String shortName) {
        try {
            List<PortfolioTransactionSlimDto> vals = portfolioService.getDealPortfolioValuation(shortName);
            if (vals == null || vals.isEmpty()) log.info("[ProactiveMonitoring] SNAPSHOT   valuations — empty");
            else log.info("[ProactiveMonitoring] SNAPSHOT   valuations — count={}", vals.size());
            return vals;
        } catch (Exception e) { log.warn("[ProactiveMonitoring] SNAPSHOT   valuations — error: {}", e.getMessage()); return null; }
    }

    private FicheESGModelDTO fetchEsg(String shortName) {
        try {
            FicheESGModelDTO esg = portfolioService.getPortfolioDealEsg(shortName);
            if (esg == null) log.info("[ProactiveMonitoring] SNAPSHOT   ESG — null");
            else log.info("[ProactiveMonitoring] SNAPSHOT   ESG — grade={}", safeStr(esg.getCurrentGrade()));
            return esg;
        } catch (Exception e) { log.warn("[ProactiveMonitoring] SNAPSHOT   ESG — error: {}", e.getMessage()); return null; }
    }

    private List<ESGActionPlanDto> fetchVcp(Deal deal) {
        try {
            List<ESGActionPlanDto> vcp = portfolioService.getPortfolioDealValueCreationPlanSystemWide(deal);
            if (vcp == null || vcp.isEmpty()) log.info("[ProactiveMonitoring] SNAPSHOT   VCP — empty");
            else {
                long atRisk    = vcp.stream().filter(a -> "AT_RISK".equals(a.getPlannedCompletionDateState())).count();
                long completed = vcp.stream().filter(a -> a.getRealEndDate() != null).count();
                log.info("[ProactiveMonitoring] SNAPSHOT   VCP — total={} completed={} atRisk={}", vcp.size(), completed, atRisk);
            }
            return vcp;
        } catch (Exception e) { log.warn("[ProactiveMonitoring] SNAPSHOT   VCP — error: {}", e.getMessage()); return null; }
    }

    private DealMetrics fetchDealMetrics(Long companyId, Long dealId, String category) {
        try {
            DealMetrics m = dealMetricsService.getMetricsByCompanyAndDeal(companyId, dealId, category);
            if (m == null || m.getExcelLikeData() == null || m.getExcelLikeData().isEmpty())
                log.info("[ProactiveMonitoring] SNAPSHOT   {} — empty", category);
            else {
                int total = m.getExcelLikeData().values().stream().mapToInt(List::size).sum();
                log.info("[ProactiveMonitoring] SNAPSHOT   {} — {} entries across {} periods",
                        category, total, m.getExcelLikeData().size());
            }
            return m;
        } catch (Exception e) { log.warn("[ProactiveMonitoring] SNAPSHOT   {} — error: {}", category, e.getMessage()); return null; }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private int size(List<?> list)    { return list == null ? 0 : list.size(); }
    private int countMetrics(DealMetrics m) {
        if (m == null || m.getExcelLikeData() == null) return 0;
        return m.getExcelLikeData().values().stream().mapToInt(List::size).sum();
    }
    private static String formatPct(Double v) { return v == null ? "—" : String.format("%.1f%%", v * 100); }
    private static String formatX  (Double v) { return v == null ? "—" : String.format("%.2fx", v); }
    private static String formatUsd (Double v) { return v == null ? "—" : String.format("$%,.0f", v); }
    private static String safeStr   (String v) { return v != null ? v : ""; }
}
