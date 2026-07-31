package com.africinvest.erp.service.impl.ai.reporting;

import com.africinvest.erp.agentic.reporting.model.ChartPlacement;
import com.africinvest.erp.agentic.reporting.model.TemplateSlot;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Format-specific bridge between an uploaded template and the slot schema.
 *
 * <p>The parser owns placement entirely: it discovers addressable slots, and it
 * is the only component that writes content back into them. The model never sees
 * document XML and never emits a finished document — it only supplies the text
 * for a given slot id. This is what keeps formatting fidelity and deterministic
 * placement out of the model's hands.
 */
interface TemplateParser {

    /** Matches explicit author placeholders such as {@code {{REVENUE}}} or {@code {{exec_summary}}}. */
    Pattern MARKER_PATTERN = Pattern.compile("\\{\\{\\s*([A-Za-z0-9_]+)\\s*\\}\\}");

    /**
     * Phase 1 — discover fillable slots with stable structural ids and context.
     * Runs the fallback chain (explicit markers → structural emptiness) with no
     * model involvement. {@code agentName} and {@code description} are left null
     * for the LLM to fill in afterwards.
     */
    List<TemplateSlot> discoverSlots(byte[] bytes);

    /**
     * Phase 3 — write each resolved value into its exact slot by id, inheriting
     * the existing formatting of the node, and return the filled document bytes.
     * Slots absent from the map are left untouched.
     */
    byte[] writeBack(byte[] bytes, Map<String, String> contentBySlotId);

    /**
     * Phase 3 (charts) — draw each resolved chart into its location and return the new
     * document bytes. Placement and data are decided in code (the model never produces a
     * number); the parser only renders. Default no-op for formats without chart support.
     */
    default byte[] writeCharts(byte[] bytes, List<ChartPlacement> charts) {
        return bytes;
    }

    /**
     * Renders the document to a read-only, slide-like HTML reconstruction (approximate
     * fidelity) — used for the filled-document preview. Editing now happens on the
     * title-grouped marks outline, not on a reconstructed slide.
     */
    String renderSlidesHtml(byte[] bytes);

    /** File extension for the output document (without dot). */
    String outputExtension();

    /** MIME type for the HTTP response. */
    String outputContentType();

    /**
     * Coarse type guess from a slot's surrounding context (heading, label,
     * column header). Drives type-aware generation and validation downstream.
     */
    static String guessType(String context) {
        if (context == null || context.isBlank()) return TemplateSlot.TYPE_PROSE;
        String c = context.toLowerCase();
        if (c.contains("date") || c.contains("period") || c.contains("as of")
                || c.contains("year") || c.contains("founded") || c.contains("inception")) {
            return TemplateSlot.TYPE_DATE;
        }
        if (c.contains("amount") || c.contains("nav") || c.contains("revenue") || c.contains("ebitda")
                || c.contains("capital") || c.contains("commitment") || c.contains("valuation")
                || c.contains("investment") || c.contains("ticket") || c.contains("proceeds")
                || c.contains("distribution") || c.contains("contribution") || c.contains("turnover")
                || c.contains("fmv") || c.contains("fair value") || c.contains("fair market")
                || c.contains("equity") || c.contains("debt") || c.contains("deal size")
                || c.contains("$") || c.contains("usd") || c.contains("eur") || c.contains("aum")) {
            return TemplateSlot.TYPE_CURRENCY;
        }
        if (c.contains("%") || c.contains("irr") || c.contains("moic") || c.contains("tvpi")
                || c.contains("dpi") || c.contains("rate") || c.contains("ratio") || c.contains("multiple")
                || c.contains("percentage") || c.contains("ownership") || c.contains("stake")
                || c.contains("shareholding") || c.contains("employees")) {
            return TemplateSlot.TYPE_VALUE;
        }
        if (c.contains("list") || c.contains("companies") || c.contains("portfolio")
                || c.contains("investors") || c.contains("holdings") || c.contains("deals")) {
            return TemplateSlot.TYPE_LIST;
        }
        return TemplateSlot.TYPE_PROSE;
    }
}
