package com.africinvest.erp.service.ai.reporting;

import com.africinvest.erp.agentic.reporting.model.OutlineDto;
import com.africinvest.erp.dto.ai.reporting.ReportEditResponseDto;
import reactor.core.publisher.Flux;

import java.util.function.Consumer;

public interface IReportGenerationService {

    String generateHtmlReport(OutlineDto outline, String templateId, String reportTitle);

    Flux<String> generateHtmlReportStream(OutlineDto outline, String templateId, String reportTitle);

    /**
     * Drives report generation synchronously, calling {@code onEvent} for each SSE JSON string
     * as soon as it is ready. Unlike {@code generateHtmlReportStream}, this method does NOT buffer
     * all events before delivering them — the caller receives progress updates in real time.
     * Returns the final assembled HTML so the caller can persist it to the report history.
     */
    String streamReport(OutlineDto outline, String templateId, String reportTitle, Consumer<String> onEvent);

    /**
     * Applies a chat-driven edit to an existing HTML report.
     * Returns an HTML response (kind=HTML) if changes were applied, or a MESSAGE response
     * if clarification is needed.
     */
    ReportEditResponseDto editReport(String prompt, String currentHtml);
}
