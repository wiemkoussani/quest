package com.africinvest.erp.service.monitoring;

import com.africinvest.erp.agentic.model.news.ArticleResultDTO;
import com.africinvest.erp.domain.monitoring.MonitoringReportHistory;
import com.africinvest.erp.dto.monitoring.MonitoringReportHistorySummaryDTO;
import com.africinvest.erp.dto.monitoring.MonitoringResponseDTO;
import com.africinvest.erp.repository.monitoring.MonitoringReportHistoryRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

/**
 * Persists every monitoring run as JSON so the PDF export and a UI history view
 * survive app restarts. The stored payload is everything needed to rebuild the
 * exact MonitoringResponseDTO the live endpoint would have returned, plus
 * regenerate the PDF on demand — the PDF itself is never stored.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MonitoringReportHistoryService {

    private final MonitoringReportHistoryRepository repository;
    private final ObjectMapper objectMapper;

    private record Payload(
            MonitoringAnalysisReport report,
            List<ArticleResultDTO> sourceArticles,
            String financialSnapshot,
            Integer lookbackDays
    ) {}

    /** Called at the end of every pipeline run. Never throws — a persistence failure must not break the live response. */
    public void record(String companyName, Long dealId, MonitoringAnalysisReport report,
                        List<ArticleResultDTO> sourceArticles, String financialSnapshot, int lookbackDays) {
        try {
            Payload payload = new Payload(report, sourceArticles, financialSnapshot, lookbackDays);

            long riskAlertCount = report.alerts() == null ? 0
                    : report.alerts().stream().filter(a -> "risk".equalsIgnoreCase(a.type())).count();
            long oppAlertCount = report.alerts() == null ? 0
                    : report.alerts().stream().filter(a -> "opportunity".equalsIgnoreCase(a.type())).count();

            MonitoringReportHistory entity = new MonitoringReportHistory();
            entity.setCompanyName(companyName);
            entity.setDealId(dealId);
            entity.setGeneratedAt(LocalDateTime.now());
            entity.setRiskLevel(report.analysis() != null ? report.analysis().getRiskLevel() : null);
            entity.setSignalCount(report.signalCount());
            entity.setStressSignalCount(report.stressSignalCount());
            entity.setRiskAlertCount((int) riskAlertCount);
            entity.setOppAlertCount((int) oppAlertCount);
            entity.setPartial(report.isPartial());
            entity.setReportJson(objectMapper.writeValueAsString(payload));

            repository.save(entity);
            log.info("[MonitoringHistory] recorded — company={} riskLevel={} riskAlerts={} oppAlerts={}",
                    companyName, entity.getRiskLevel(), riskAlertCount, oppAlertCount);
        } catch (Exception e) {
            log.error("[MonitoringHistory] failed to record run — company={} error={}", companyName, e.getMessage(), e);
        }
    }

    public List<MonitoringReportHistorySummaryDTO> listFor(String companyName) {
        return repository.findByCompanyNameIgnoreCaseOrderByGeneratedAtDesc(companyName.toLowerCase(Locale.ROOT).strip())
                .stream()
                .map(h -> MonitoringReportHistorySummaryDTO.builder()
                        .id(h.getId())
                        .companyName(h.getCompanyName())
                        .generatedAt(h.getGeneratedAt().toString())
                        .riskLevel(h.getRiskLevel())
                        .signalCount(h.getSignalCount())
                        .stressSignalCount(h.getStressSignalCount())
                        .riskAlertCount(h.getRiskAlertCount())
                        .oppAlertCount(h.getOppAlertCount())
                        .partial(Boolean.TRUE.equals(h.getPartial()))
                        .build())
                .toList();
    }

    public MonitoringResponseDTO detail(Long id) {
        MonitoringReportHistory entity = repository.findById(id).orElse(null);
        if (entity == null) return null;
        Payload payload = readPayload(entity);
        if (payload == null) return null;

        MonitoringAnalysisReport report = payload.report();
        return MonitoringResponseDTO.builder()
                .company(entity.getCompanyName())
                .generatedAt(entity.getGeneratedAt().toString())
                .analysis(report.analysis())
                .signalCount(report.signalCount())
                .stressSignalCount(report.stressSignalCount())
                .sourceArticles(payload.sourceArticles())
                .articleSignals(report.articleSignals())
                .alerts(report.alerts())
                .lookbackDays(payload.lookbackDays())
                .financialSnapshot(payload.financialSnapshot())
                .partial(report.isPartial())
                .warnings(report.warnings())
                .build();
    }

    /** Company name for a stored run — used by the PDF-regen endpoint for the filename/cover. */
    public String companyNameFor(Long id) {
        return repository.findById(id).map(MonitoringReportHistory::getCompanyName).orElse(null);
    }

    /** Backs MonitoringAnalysisService.getLastReport. */
    public MonitoringAnalysisReport latestReportFor(String companyName) {
        MonitoringReportHistory entity = repository
                .findFirstByCompanyNameIgnoreCaseOrderByGeneratedAtDesc(companyName.toLowerCase(Locale.ROOT).strip())
                .orElse(null);
        if (entity == null) return null;
        Payload payload = readPayload(entity);
        return payload != null ? payload.report() : null;
    }

    public MonitoringAnalysisReport reportFor(Long id) {
        MonitoringReportHistory entity = repository.findById(id).orElse(null);
        if (entity == null) return null;
        Payload payload = readPayload(entity);
        return payload != null ? payload.report() : null;
    }

    private Payload readPayload(MonitoringReportHistory entity) {
        try {
            return objectMapper.readValue(entity.getReportJson(), Payload.class);
        } catch (Exception e) {
            log.error("[MonitoringHistory] failed to deserialize stored report — id={} error={}",
                    entity.getId(), e.getMessage(), e);
            return null;
        }
    }
}
