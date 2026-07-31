package com.africinvest.erp.service.ai.reporting;

import java.util.List;

/**
 * Renders an uploaded template (.pptx / .docx) to faithful per-page images so the
 * Phase 1 mark-review UI can show the real document with mark pins overlaid, and the
 * Phase 2 result can be previewed as it actually looks.
 *
 * <p>Rendering is delegated to LibreOffice headless (pptx/docx → PDF) and PDFBox
 * (PDF → PNG), which reproduces the deck far more faithfully than an HTML
 * approximation. It is best-effort: any failure (LibreOffice missing, conversion
 * timeout) yields an empty list so the caller can fall back to the text outline.
 */
public interface ITemplateRenderService {

    /**
     * Renders each page to a base64 PNG {@code data:} URL, in page order.
     *
     * @param documentBytes the raw .pptx/.docx bytes
     * @param filename       original filename (its extension picks the input filter)
     * @return one {@code data:image/png;base64,…} string per page, or an empty list on failure
     */
    List<String> renderPageImages(byte[] documentBytes, String filename);
}
