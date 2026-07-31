package com.africinvest.erp.service.ai.reporting;

import com.africinvest.erp.agentic.reporting.model.TemplateMark;
import com.africinvest.erp.dto.ai.reporting.FillTemplateResponseDto;
import com.africinvest.erp.dto.ai.reporting.MarkTemplateResponseDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ITemplateReportService {

    /** Phase 1 — detect fill locations in an unmarked template and return editable marks (+ a preview) for the user to verify in the UI. */
    MarkTemplateResponseDto markTemplate(MultipartFile file, String subject);

    /** Phase 2 — generate real data for the user-confirmed marks and write it back into the template in place. */
    FillTemplateResponseDto fillTemplate(MultipartFile file, String subject, List<TemplateMark> marks);

    /**
     * Phase 2 (chat edit) — a natural-language change to the already-filled report. Interprets which
     * box(es) the request targets and how (replace verbatim / reword / re-fetch from data), applies it
     * to the marks, and re-fills incrementally so only the edited boxes regenerate. {@code marks} carry
     * each box's prior value (cachedValue) so untouched boxes are reused as-is.
     */
    FillTemplateResponseDto editTemplate(MultipartFile file, String subject, List<TemplateMark> marks, String prompt);
}
