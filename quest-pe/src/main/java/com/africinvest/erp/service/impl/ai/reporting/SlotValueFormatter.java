package com.africinvest.erp.service.impl.ai.reporting;

import com.africinvest.erp.agentic.reporting.model.TemplateSlot;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Type-aware formatting applied to raw LLM-generated values before write-back.
 *
 * <p>This layer is purely deterministic — no model calls. It normalises each
 * value to the form expected by its slot type, enforces the slot's character
 * capacity, and applies the gap policy when the value is absent.
 */
class SlotValueFormatter {

    static final String GAP_PLACEHOLDER = "—";

    /**
     * Fragments that signal the model wrote an explanation about missing data
     * instead of returning an empty string as instructed. Matched case-insensitively
     * against the first 120 characters of the value to avoid false positives on
     * legitimate prose that happens to use these words mid-sentence.
     */
    private static final List<String> NO_DATA_SIGNALS = List.of(
            "not found in the system",
            "does not contain",
            "no data available",
            "no specific detail",
            "no records found",
            "not available in the system",
            "could not be found",
            "cannot be found",
            "not exist",
            "source text does not",
            "no information available",
            "manual narrative"
    );

    private SlotValueFormatter() {}

    /**
     * Formats {@code rawValue} for the given slot type and character budget.
     * Returns {@link #GAP_PLACEHOLDER} when the value is blank or when the model
     * returned an explanatory "not found" message instead of actual content.
     *
     * @param type          one of the {@code TYPE_*} constants on {@link TemplateSlot}
     * @param rawValue      the string produced by the generation step
     * @param capacityChars approximate character budget derived from node geometry;
     *                      0 means unknown — no truncation is applied
     */
    static String format(String type, String rawValue, int capacityChars) {
        if (rawValue == null || rawValue.isBlank()) return GAP_PLACEHOLDER;
        if (isNoDataSignal(rawValue)) return GAP_PLACEHOLDER;

        return switch (type == null ? TemplateSlot.TYPE_PROSE : type) {
            case TemplateSlot.TYPE_PROSE -> formatProse(rawValue.trim(), capacityChars);
            case TemplateSlot.TYPE_LIST  -> formatList(rawValue.trim());
            case TemplateSlot.TYPE_DATE  -> rawValue.trim().replaceAll("\\s+", " ");
            case TemplateSlot.TYPE_CURRENCY, TemplateSlot.TYPE_VALUE -> rawValue.trim().replaceAll("\\s+", " ");
            default -> rawValue.trim();
        };
    }

    // -------------------------------------------------------------------------

    private static String formatProse(String value, int capacity) {
        if (capacity <= 0 || value.length() <= capacity) return value;
        // Truncate at last word boundary before the limit.
        int cut = value.lastIndexOf(' ', capacity - 1);
        if (cut < capacity / 2) cut = capacity - 1;
        return value.substring(0, cut).trim() + "…";
    }

    private static String formatList(String value) {
        if (value.contains("\n")) return value;
        // Prefer semicolons, then commas as list delimiters.
        String delimiter = value.contains(";") ? ";" : (value.contains(",") ? "," : null);
        if (delimiter == null) return value;
        return Arrays.stream(value.split(delimiter))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.joining("\n"));
    }

    /** Returns true when the value looks like a "no data" explanation from the model. */
    private static boolean isNoDataSignal(String value) {
        String probe = value.substring(0, Math.min(value.length(), 120)).toLowerCase();
        return NO_DATA_SIGNALS.stream().anyMatch(probe::contains);
    }
}
