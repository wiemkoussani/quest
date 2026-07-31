package com.africinvest.erp.service.monitoring;

import com.africinvest.erp.agentic.model.news.ArticleResultDTO;
import com.africinvest.erp.domain.deal.Deal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Per-deal orchestrator called by the nightly ProactiveMonitoringAgent.
 * Runs the tool-calling analysis pipeline with snapshot trigger context,
 * then routes notifications.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MonitoringAgentService {

    private final MonitoringAnalysisService     analysisService;
    private final MonitoringNotificationService notificationService;

    public MonitoringAnalysisReport run(Deal deal, MonitoringTrigger trigger) {
        String company = deal.getDealName();
        log.info("[MonitoringAgent] run START — company={} newArticles={} snapshotChanges={}",
                company, trigger.newArticleCount(), trigger.snapshotChanges().size());

        List<ArticleResultDTO> articles = trigger.newArticles();
        log.info("[MonitoringAgent] using {} net-new articles for company={}", articles.size(), company);

        MonitoringAnalysisReport report = analysisService.analyze(
                company, articles, trigger.snapshotText(), trigger.snapshotChanges());

        log.info("[MonitoringAgent] pipeline complete — company={} signals={} stress={} alerts={} partial={}",
                company, report.signalCount(), report.stressSignalCount(),
                report.alerts().size(), report.isPartial());

        try {
            notificationService.route(deal, report);
        } catch (Exception e) {
            log.error("[MonitoringAgent] Notification routing failed — company={} error={}", company, e.getMessage(), e);
        }

        return report;
    }
}
