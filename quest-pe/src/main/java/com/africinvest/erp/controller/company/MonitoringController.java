package com.africinvest.erp.controller.company;

import com.africinvest.erp.agentic.model.news.ArticleResultDTO;
import com.africinvest.erp.agentic.tool.portfolioTool.PortfolioToolImpl;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.dto.monitoring.MonitoringResponseDTO;
import com.africinvest.erp.service.monitoring.FinancialSnapshotService;
import com.africinvest.erp.service.monitoring.MonitoringAnalysisReport;
import com.africinvest.erp.service.monitoring.MonitoringAnalysisService;
import com.africinvest.erp.service.scraper.NewsScrapingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/erp/companies")
public class MonitoringController {

    private static final int LOOKBACK_DAYS = 90;

    private final MonitoringAnalysisService monitoringAnalysisService;
    private final NewsScrapingService       newsScrapingService;
    private final PortfolioToolImpl         portfolioTool;
    private final FinancialSnapshotService  financialSnapshotService;

    @GetMapping("/{companyName}/intelligence-monitoring")
    public ResponseEntity<MonitoringResponseDTO> getMonitoring(@PathVariable String companyName) {

        log.info("[Monitoring] REQUEST — company={} lookbackDays={}", companyName, LOOKBACK_DAYS);

        Deal deal = portfolioTool.resolveDealEntityByCompanyName(companyName);
        String financialSnapshot = null;
        if (deal != null) {
            Long companyId = financialSnapshotService.resolveCompanyId(deal);
            financialSnapshot = financialSnapshotService.build(deal, companyId);
        } else {
            log.info("[Monitoring] No deal found for company={} — proceeding without financial snapshot", companyName);
        }

        List<ArticleResultDTO> articles = newsScrapingService.getCompanyNews(
                companyName, List.of(), LOOKBACK_DAYS);

        log.info("[Monitoring] articles fetched={}", articles.size());

        boolean hasPortfolioData = financialSnapshot != null && !financialSnapshot.isBlank()
                && !financialSnapshot.contains("(no financial monitoring data recorded)");
        if (articles.isEmpty() && !hasPortfolioData) {
            log.info("[Monitoring] No articles and no portfolio data — company={}", companyName);
            String failureText = "No monitoring analysis could be generated for " + companyName
                    + ": no recent news articles were found in the last " + LOOKBACK_DAYS
                    + " days and no portfolio financial data is on record. Analysis requires at least one of these data sources.";
            return ResponseEntity.ok(MonitoringResponseDTO.builder()
                    .company(companyName)
                    .generatedAt(java.time.Instant.now().toString())
                    .analysis(com.africinvest.erp.dto.monitoring.MonitoringAnalysisDTO.builder()
                            .analysis(failureText)
                            .strengths(List.of())
                            .weaknesses(List.of())
                            .opportunities(List.of())
                            .threats(List.of())
                            .riskLevel("Unknown")
                            .confidenceExplanation("No data sources available for this company.")
                            .build())
                    .signalCount(0)
                    .stressSignalCount(0)
                    .sourceArticles(List.of())
                    .articleSignals(List.of())
                    .alerts(List.of())
                    .lookbackDays(LOOKBACK_DAYS)
                    .financialSnapshot(financialSnapshot)
                    .partial(true)
                    .warnings(List.of(failureText))
                    .build());
        }

        MonitoringAnalysisReport report = monitoringAnalysisService.analyze(
                companyName, articles, financialSnapshot);

        log.info("[Monitoring] pipeline complete — signalCount={} stressCount={} alerts={} partial={}",
                report.signalCount(), report.stressSignalCount(), report.alerts().size(), report.isPartial());

        return ResponseEntity.ok(MonitoringResponseDTO.builder()
                .company(companyName)
                .generatedAt(java.time.Instant.now().toString())
                .analysis(report.analysis())
                .signalCount(report.signalCount())
                .stressSignalCount(report.stressSignalCount())
                .sourceArticles(articles)
                .articleSignals(report.articleSignals())
                .alerts(report.alerts())
                .lookbackDays(LOOKBACK_DAYS)
                .financialSnapshot(financialSnapshot)
                .partial(report.isPartial())
                .warnings(report.warnings())
                .build());
    }
}
