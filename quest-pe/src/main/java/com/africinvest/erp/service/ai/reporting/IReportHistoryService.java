package com.africinvest.erp.service.ai.reporting;

import com.africinvest.erp.dto.ai.reporting.SaveReportRequestDto;
import com.africinvest.erp.dto.ai.reporting.SavedReportDto;
import com.africinvest.erp.dto.ai.reporting.SavedReportSummaryDto;
import java.util.List;

/**
 * Persists generated reports per user so the reporting UI can show a history of
 * previous reports, reopen them for editing and export them again.
 */
public interface IReportHistoryService {

    /** Lists the connected user's saved reports, most recently updated first. Html is not included. */
    List<SavedReportSummaryDto> listReports();

    /** Loads a full saved report (including html) so it can be reopened in the editor. */
    SavedReportDto getReport(Long id);

    /** Saves a new report and returns it with its assigned id. */
    SavedReportDto saveReport(SaveReportRequestDto request);

    /** Overwrites an existing report's title/html after the user edited it. */
    SavedReportDto updateReport(Long id, SaveReportRequestDto request);

    /** Deletes a report from the connected user's history. */
    void deleteReport(Long id);

    /**
     * Persists a freshly generated report for the connected user (auto-save at the end of
     * generation). Returns the saved report id, or null when saving failed — generation results
     * must still reach the user even if history persistence fails.
     */
    Long saveGeneratedReport(String title, String subject, String templateId, String html);
}
