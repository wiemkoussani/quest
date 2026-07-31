package com.africinvest.erp.dto.ai.reporting;

import com.africinvest.erp.agentic.reporting.model.TemplateMark;

import java.io.Serializable;
import java.util.List;

/**
 * Result of Phase 1 (auto-mark). Always HTTP 200.
 *
 * <p>{@code MARKED} carries the editable marks plus {@code slideImages} — one faithful
 * base64 PNG per slide — so the review UI shows the real document with each mark drawn
 * as a numbered pin (via the mark's {@link TemplateMark#box()}). {@code slideImages} is
 * empty when faithful rendering is unavailable; the UI then falls back to the text
 * outline. {@code MESSAGE} is a conversational reply (no fill locations found,
 * unsupported file) shown as chat.
 */
public record MarkTemplateResponseDto(
        String kind,
        List<TemplateMark> marks,
        List<String> slideImages,
        String message
) implements Serializable {

    public static MarkTemplateResponseDto marked(List<TemplateMark> marks, List<String> slideImages) {
        return new MarkTemplateResponseDto("MARKED", marks,
                slideImages == null ? List.of() : slideImages, null);
    }

    public static MarkTemplateResponseDto message(String message) {
        return new MarkTemplateResponseDto("MESSAGE", List.of(), List.of(), message);
    }
}
