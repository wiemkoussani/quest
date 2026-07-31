package com.africinvest.erp.dto.ai.reporting;

import java.io.Serializable;
import java.util.Base64;
import java.util.List;

/**
 * Result of Phase 2 (fill). Always HTTP 200.
 *
 * <p>{@code FILLED} carries the filled document ({@code fileBase64} for download) plus a faithful
 * preview: {@code slideImages} — one rendered PNG (data URL) per slide of the ACTUAL filled deck
 * (LibreOffice → PDF → PNG), which is what downloads. {@code slidesHtml} is the approximate HTML
 * reconstruction, kept as a fallback when faithful rendering is unavailable. {@code MESSAGE} is a
 * conversational reply shown as chat.
 */
public record FillTemplateResponseDto(
        String kind,
        String slidesHtml,
        List<String> slideImages,
        String fileBase64,
        String contentType,
        String extension,
        String message,
        List<String> unfilledSlots,
        List<ChartSeries> charts,
        List<String> markValues,
        /** Chat reply for the edit flow ("Updated the Investment thesis."); null for a plain fill. */
        String reply
) implements Serializable {

    public static FillTemplateResponseDto filled(byte[] documentBytes, String slidesHtml,
                                                 List<String> slideImages,
                                                 String contentType, String extension,
                                                 List<String> unfilledSlots, List<ChartSeries> charts,
                                                 List<String> markValues) {
        return new FillTemplateResponseDto("FILLED", slidesHtml,
                slideImages == null ? List.of() : List.copyOf(slideImages),
                Base64.getEncoder().encodeToString(documentBytes), contentType, extension,
                null, unfilledSlots == null ? List.of() : List.copyOf(unfilledSlots),
                charts == null ? List.of() : List.copyOf(charts),
                markValues == null ? List.of() : List.copyOf(markValues), null);
    }

    public static FillTemplateResponseDto message(String message) {
        return new FillTemplateResponseDto("MESSAGE", null, List.of(), null, null, null, message,
                List.of(), List.of(), List.of(), null);
    }

    /** Returns a copy carrying a chat reply (used by the edit flow). */
    public FillTemplateResponseDto withReply(String chatReply) {
        return new FillTemplateResponseDto(kind, slidesHtml, slideImages, fileBase64, contentType,
                extension, message, unfilledSlots, charts, markValues, chatReply);
    }
}
