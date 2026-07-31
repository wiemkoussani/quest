package com.africinvest.erp.controller.monitoring;

import com.africinvest.erp.dto.monitoring.MonitoringReportHistorySummaryDTO;
import com.africinvest.erp.dto.monitoring.MonitoringResponseDTO;
import com.africinvest.erp.service.monitoring.MonitoringAnalysisReport;
import com.africinvest.erp.service.monitoring.MonitoringReportExportService;
import com.africinvest.erp.service.monitoring.MonitoringReportHistoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/erp/monitoring")
@RequiredArgsConstructor
@Slf4j
public class MonitoringHistoryController {

    private final MonitoringReportHistoryService historyService;
    private final MonitoringReportExportService exportService;

    @GetMapping("/{companyName}/history")
    public ResponseEntity<List<MonitoringReportHistorySummaryDTO>> getHistory(@PathVariable String companyName) {
        return ResponseEntity.ok(historyService.listFor(companyName));
    }

    @GetMapping("/history/{id}")
    public ResponseEntity<MonitoringResponseDTO> getHistoryDetail(@PathVariable Long id) {
        MonitoringResponseDTO detail = historyService.detail(id);
        if (detail == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(detail);
    }

    @GetMapping("/history/{id}/pdf")
    public ResponseEntity<byte[]> getHistoryPdf(@PathVariable Long id) {
        String companyName = historyService.companyNameFor(id);
        MonitoringAnalysisReport report = historyService.reportFor(id);
        if (companyName == null || report == null) return ResponseEntity.notFound().build();

        try {
            byte[] pdf = exportService.export(companyName, report);
            String filename = buildFilename(companyName);

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .header(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate")
                    .body(pdf);
        } catch (IOException e) {
            log.error("[MonitoringHistory] PDF regeneration failed — id={} error={}", id, e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }

    private String buildFilename(String companyName) {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String sanitized = companyName
                .replaceAll("[^a-zA-Z0-9\\-_]", "_")
                .replaceAll("_+", "_")
                .toLowerCase();
        return "monitoring-report_" + sanitized + "_" + date + ".pdf";
    }
}
