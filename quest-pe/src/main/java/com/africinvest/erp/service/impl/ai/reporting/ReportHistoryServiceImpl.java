package com.africinvest.erp.service.impl.ai.reporting;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.ai.reporting.SavedReport;
import com.africinvest.erp.dto.ai.reporting.SaveReportRequestDto;
import com.africinvest.erp.dto.ai.reporting.SavedReportDto;
import com.africinvest.erp.dto.ai.reporting.SavedReportSummaryDto;
import com.africinvest.erp.repository.ai.reporting.SavedReportRepository;
import com.africinvest.erp.service.ai.reporting.IReportHistoryService;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportHistoryServiceImpl implements IReportHistoryService {

    private final SavedReportRepository savedReportRepository;
    private final SessionBean sessionBean;

    @Override
    @Transactional(readOnly = true)
    public List<SavedReportSummaryDto> listReports() {
        return savedReportRepository.findByUser_IdOrderByUpdatedAtDesc(sessionBean.getUserId())
            .stream()
            .map(this::toSummaryDto)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SavedReportDto getReport(Long id) {
        return toDto(findOwnedReport(id));
    }

    @Override
    @Transactional
    public SavedReportDto saveReport(SaveReportRequestDto request) {
        SavedReport report = new SavedReport(
            request.getTitle(), request.getSubject(), request.getTemplateId(),
            request.getHtml(), sessionBean.getUser());
        return toDto(savedReportRepository.save(report));
    }

    @Override
    @Transactional
    public SavedReportDto updateReport(Long id, SaveReportRequestDto request) {
        SavedReport report = findOwnedReport(id);
        report.setTitle(request.getTitle());
        report.setSubject(request.getSubject());
        if (request.getTemplateId() != null) {
            report.setTemplateId(request.getTemplateId());
        }
        report.setHtml(request.getHtml());
        report.setUpdatedAt(LocalDateTime.now());
        return toDto(savedReportRepository.save(report));
    }

    @Override
    @Transactional
    public void deleteReport(Long id) {
        savedReportRepository.delete(findOwnedReport(id));
    }

    @Override
    public Long saveGeneratedReport(String title, String subject, String templateId, String html) {
        try {
            SavedReport report = new SavedReport(title, subject, templateId, html, sessionBean.getUser());
            return savedReportRepository.save(report).getId();
        } catch (Exception e) {
            log.error("Auto-saving generated report to history failed", e);
            return null;
        }
    }

    private SavedReport findOwnedReport(Long id) {
        return savedReportRepository.findByIdAndUser_Id(id, sessionBean.getUserId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Report not found: " + id));
    }

    private SavedReportSummaryDto toSummaryDto(SavedReport report) {
        return new SavedReportSummaryDto(
            report.getId(), report.getTitle(), report.getSubject(), report.getTemplateId(),
            report.getCreatedAt(), report.getUpdatedAt());
    }

    private SavedReportDto toDto(SavedReport report) {
        return new SavedReportDto(
            report.getId(), report.getTitle(), report.getSubject(), report.getTemplateId(),
            report.getHtml(), report.getCreatedAt(), report.getUpdatedAt());
    }
}
