package com.africinvest.erp.controller.ai.reporting;

import com.africinvest.erp.dto.ai.reporting.SubjectRequestDto;
import com.africinvest.erp.dto.ai.reporting.OutlineEditRequestDto;
import com.africinvest.erp.dto.ai.reporting.ExportRequestDto;
import com.africinvest.erp.dto.ai.reporting.GenerateReportRequestDto;
import com.africinvest.erp.dto.ai.reporting.GenerateReportResponseDto;
import com.africinvest.erp.dto.ai.reporting.ReportEditRequestDto;
import com.africinvest.erp.dto.ai.reporting.ReportEditResponseDto;
import com.africinvest.erp.dto.ai.reporting.SaveReportRequestDto;
import com.africinvest.erp.dto.ai.reporting.SavedReportDto;
import com.africinvest.erp.dto.ai.reporting.SavedReportSummaryDto;
import com.africinvest.erp.service.ai.reporting.IReportHistoryService;
import com.africinvest.erp.agentic.reporting.model.OutlineResponse;
import com.africinvest.erp.agentic.reporting.model.TemplateMark;
import com.africinvest.erp.agentic.reporting.template.TemplateStyleConfig;
import com.africinvest.erp.service.ai.reporting.IReportingOutlineService;
import com.africinvest.erp.service.ai.reporting.ITemplateRegistry;
import com.africinvest.erp.service.ai.reporting.IReportGenerationService;
import com.africinvest.erp.service.ai.reporting.IReportExportService;
import com.africinvest.erp.dto.ai.reporting.FillTemplateResponseDto;
import com.africinvest.erp.dto.ai.reporting.MarkTemplateResponseDto;
import com.africinvest.erp.service.ai.reporting.ITemplateReportService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/erp/ai/reporting")
public class ReportingController {

    private final IReportingOutlineService outlineService;
    private final ITemplateRegistry templateRegistry;
    private final IReportGenerationService reportGenerationService;
    private final IReportExportService reportExportService;
    private final ITemplateReportService templateReportService;
    private final IReportHistoryService reportHistoryService;
    private final ObjectMapper objectMapper;

    public ReportingController(IReportingOutlineService outlineService,
                               ITemplateRegistry templateRegistry,
                               IReportGenerationService reportGenerationService,
                               IReportExportService reportExportService,
                               ITemplateReportService templateReportService,
                               IReportHistoryService reportHistoryService,
                               ObjectMapper objectMapper) {
        this.outlineService = outlineService;
        this.templateRegistry = templateRegistry;
        this.reportGenerationService = reportGenerationService;
        this.reportExportService = reportExportService;
        this.templateReportService = templateReportService;
        this.reportHistoryService = reportHistoryService;
        this.objectMapper = objectMapper;
    }

    @PostMapping("/outline")
    public ResponseEntity<OutlineResponse> generateOutline(@Valid @RequestBody SubjectRequestDto body) {
        log.info("Generating reporting outline for subject: {}", body.getSubject());
        return ResponseEntity.ok(outlineService.generateOutline(body.getSubject()));
    }

    @PostMapping("/outline/edit")
    public ResponseEntity<OutlineResponse> editOutline(@Valid @RequestBody OutlineEditRequestDto body) {
        log.info("Editing reporting outline with prompt: {}", body.getPrompt());
        return ResponseEntity.ok(outlineService.editOutline(body.getPrompt(), body.getCurrentOutline()));
    }

    @GetMapping("/templates")
    public ResponseEntity<List<TemplateStyleConfig>> getAvailableTemplates() {
        log.info("Fetching available report templates");
        return ResponseEntity.ok(templateRegistry.getAllTemplates());
    }

    @GetMapping("/templates/{id}")
    public ResponseEntity<TemplateStyleConfig> getTemplate(@PathVariable String id) {
        log.info("Fetching template: {}", id);
        return ResponseEntity.ok(templateRegistry.getTemplate(id));
    }

    @PostMapping("/generate")
    public ResponseEntity<GenerateReportResponseDto> generateReport(@Valid @RequestBody GenerateReportRequestDto body) {
        log.info("Generating report with template: {}", body.getTemplateId());

        String html = reportGenerationService.generateHtmlReport(
            body.getOutline(),
            body.getTemplateId(),
            body.getReportTitle()
        );

        Long reportId = reportHistoryService.saveGeneratedReport(
            body.getReportTitle(), body.getSubject(), body.getTemplateId(), html);

        return ResponseEntity.ok(new GenerateReportResponseDto(html, body.getTemplateId(), body.getReportTitle(), reportId));
    }

    @PostMapping("/generate/stream")
    public SseEmitter generateReportStream(@Valid @RequestBody GenerateReportRequestDto body, HttpServletRequest httpRequest) {
        log.info("Streaming report generation with template: {}", body.getTemplateId());

        // 1 hour — long enough for any report regardless of section count or model speed
        SseEmitter emitter = new SseEmitter(3_600_000L);
        SecurityContext securityContext = SecurityContextHolder.getContext();

        Thread thread = new Thread(() -> {
            RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(httpRequest), true);
            SecurityContextHolder.setContext(securityContext);
            try {
                String html = reportGenerationService.streamReport(
                    body.getOutline(), body.getTemplateId(), body.getReportTitle(),
                    json -> {
                        try {
                            emitter.send(SseEmitter.event().data(json));
                        } catch (IllegalStateException e) {
                            throw new RuntimeException("SSE emitter already completed", e);
                        } catch (IOException e) {
                            throw new RuntimeException("SSE IO error", e);
                        }
                    }
                );
                Long reportId = reportHistoryService.saveGeneratedReport(
                    body.getReportTitle(), body.getSubject(), body.getTemplateId(), html);
                if (reportId != null) {
                    emitter.send(SseEmitter.event().data("{\"type\":\"saved\",\"reportId\":" + reportId + "}"));
                }
                emitter.complete();
            } catch (Exception e) {
                log.error("Report streaming failed", e);
                try {
                    emitter.send(SseEmitter.event().data("{\"type\":\"error\",\"message\":\"" + e.getMessage() + "\"}"));
                    emitter.complete();
                } catch (Exception ignored) {
                    emitter.completeWithError(e);
                }
            } finally {
                RequestContextHolder.resetRequestAttributes();
                SecurityContextHolder.clearContext();
            }
        });
        thread.setDaemon(true);
        thread.start();

        emitter.onTimeout(emitter::complete);
        return emitter;
    }

    @PostMapping(value = "/template/mark", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MarkTemplateResponseDto> markTemplate(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "subject", required = false) String subject) {
        log.info("Auto-marking uploaded template for subject: {}", subject);
        return ResponseEntity.ok(templateReportService.markTemplate(file, subject));
    }

    @PostMapping(value = "/template/fill", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FillTemplateResponseDto> fillTemplate(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "subject", required = false) String subject,
            @RequestParam("marks") String marksJson) throws JsonProcessingException {
        log.info("Filling template for subject: {}", subject);
        List<TemplateMark> marks = List.of(objectMapper.readValue(marksJson, TemplateMark[].class));
        return ResponseEntity.ok(templateReportService.fillTemplate(file, subject, marks));
    }

    @PostMapping(value = "/template/edit", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FillTemplateResponseDto> editTemplate(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "subject", required = false) String subject,
            @RequestParam("marks") String marksJson,
            @RequestParam("prompt") String prompt) throws JsonProcessingException {
        log.info("Editing filled template via chat: {}", prompt);
        List<TemplateMark> marks = List.of(objectMapper.readValue(marksJson, TemplateMark[].class));
        return ResponseEntity.ok(templateReportService.editTemplate(file, subject, marks, prompt));
    }

    @PostMapping("/report/edit")
    public ResponseEntity<ReportEditResponseDto> editReport(@Valid @RequestBody ReportEditRequestDto body) {
        log.info("Editing report via chat with prompt: {}", body.getPrompt());
        return ResponseEntity.ok(reportGenerationService.editReport(body.getPrompt(), body.getCurrentHtml()));
    }

    @PostMapping("/export/pdf")
    public ResponseEntity<byte[]> exportToPdf(@Valid @RequestBody ExportRequestDto body) {
        log.info("Exporting to PDF: {}", body.effectiveFilename());
        byte[] bytes = reportExportService.exportToPdf(body.getHtml(), body.effectiveFilename());
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + body.effectiveFilename() + ".pdf\"")
            .header(HttpHeaders.CONTENT_TYPE, "application/pdf")
            .body(bytes);
    }

    @PostMapping("/export/word")
    public ResponseEntity<byte[]> exportToWord(@Valid @RequestBody ExportRequestDto body) {
        log.info("Exporting to Word: {}", body.effectiveFilename());
        byte[] bytes = reportExportService.exportToWord(body.getHtml(), body.effectiveFilename());
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + body.effectiveFilename() + ".docx\"")
            .header(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.wordprocessingml.document")
            .body(bytes);
    }

    @GetMapping("/reports")
    public ResponseEntity<List<SavedReportSummaryDto>> listReports() {
        log.info("Listing report history for connected user");
        return ResponseEntity.ok(reportHistoryService.listReports());
    }

    @GetMapping("/reports/{id}")
    public ResponseEntity<SavedReportDto> getReport(@PathVariable Long id) {
        log.info("Loading saved report: {}", id);
        return ResponseEntity.ok(reportHistoryService.getReport(id));
    }

    @PostMapping("/reports")
    public ResponseEntity<SavedReportDto> saveReport(@Valid @RequestBody SaveReportRequestDto body) {
        log.info("Saving report to history: {}", body.getTitle());
        return ResponseEntity.ok(reportHistoryService.saveReport(body));
    }

    @PutMapping("/reports/{id}")
    public ResponseEntity<SavedReportDto> updateReport(@PathVariable Long id,
                                                       @Valid @RequestBody SaveReportRequestDto body) {
        log.info("Updating saved report: {}", id);
        return ResponseEntity.ok(reportHistoryService.updateReport(id, body));
    }

    @DeleteMapping("/reports/{id}")
    public ResponseEntity<Void> deleteReport(@PathVariable Long id) {
        log.info("Deleting saved report: {}", id);
        reportHistoryService.deleteReport(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/export/pptx")
    public ResponseEntity<byte[]> exportToPptx(@Valid @RequestBody ExportRequestDto body) {
        log.info("Exporting to PPTX: {}", body.effectiveFilename());
        byte[] bytes = reportExportService.exportToPptx(body.getHtml(), body.effectiveFilename());
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + body.effectiveFilename() + ".pptx\"")
            .header(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.presentationml.presentation")
            .body(bytes);
    }
}
