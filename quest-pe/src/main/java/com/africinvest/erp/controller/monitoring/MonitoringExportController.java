package com.africinvest.erp.controller.monitoring;

import com.africinvest.erp.service.monitoring.MonitoringAnalysisReport;
import com.africinvest.erp.service.monitoring.MonitoringAnalysisService;
import com.africinvest.erp.service.monitoring.MonitoringReportExportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/erp/monitoring")
@RequiredArgsConstructor
@Slf4j
public class MonitoringExportController {

    private final MonitoringAnalysisService analysisService;
    private final MonitoringReportExportService exportService;

    @GetMapping("/{companyName}/export/pdf")
    public ResponseEntity<byte[]> exportPdf(@PathVariable String companyName) {
        log.info("[Export] PDF export requested — company={}", companyName);

        MonitoringAnalysisReport report = analysisService.getLastReport(companyName);

        if (report == null || report.analysis() == null) {
            log.warn("[Export] No report found for company={}", companyName);
            return ResponseEntity.notFound().build();
        }

        try {
            byte[] pdf = exportService.export(companyName, report);

            String filename = buildFilename(companyName);

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + filename + "\"")
                    .header(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate")
                    .body(pdf);

        } catch (IOException e) {
            log.error("[Export] PDF generation failed — company={} error={}", companyName, e.getMessage(), e);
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
