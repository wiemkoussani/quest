package com.africinvest.erp.agentic.reporting.model;

import java.io.Serializable;

/**
 * One addressable, fillable location inside an uploaded template.
 *
 * <p>The split between generation and placement is the governing principle of
 * template-fill mode: the model is only ever allowed to decide WHAT text goes
 * with a slot — never WHERE it goes. {@code id} is a stable structural address
 * owned by the parser (e.g. {@code slide[3]/shape[5]} or {@code marker:REVENUE});
 * the parser is the only component that writes into it.
 *
 * <p>Lifecycle of the fields:
 * <ul>
 *   <li>{@code id}, {@code type}, {@code group}, {@code context} — produced by
 *       the parser during slot discovery (Phase 1).</li>
 *   <li>{@code agentName}, {@code description} — produced by the LLM during
 *       template analysis (Phase 1), then shown to the user to confirm or edit.</li>
 * </ul>
 * The confirmed slot (with its possibly-edited {@code description}) is what
 * drives content generation and deterministic write-back in Phase 2.
 */
public record TemplateSlot(
        String id,
        String type,
        String group,
        String context,
        String agentName,
        String description,
        int capacityChars,
        MarkBox box
) implements Serializable {

    /** Slot value types — drive type-aware generation and validation. */
    public static final String TYPE_PROSE = "PROSE";
    public static final String TYPE_VALUE = "VALUE";
    public static final String TYPE_DATE = "DATE";
    public static final String TYPE_CURRENCY = "CURRENCY";
    public static final String TYPE_LIST = "LIST";

    /** Discovery-time factory — agentName/description are filled in later by the LLM. */
    public static TemplateSlot discovered(String id, String type, String group, String context) {
        return new TemplateSlot(id, type, group, context, null, null, 500, null);
    }

    /** Discovery-time factory with explicit capacity (chars) derived from the node's geometry. */
    public static TemplateSlot discovered(String id, String type, String group, String context, int capacityChars) {
        return new TemplateSlot(id, type, group, context, null, null, capacityChars, null);
    }

    /** Discovery-time factory carrying the node's on-slide box for the review overlay. */
    public static TemplateSlot discovered(String id, String type, String group, String context,
                                          int capacityChars, MarkBox box) {
        return new TemplateSlot(id, type, group, context, null, null, capacityChars, box);
    }

    /** Returns a copy with the LLM-assigned agent and description applied. */
    public TemplateSlot withResolution(String agentName, String description) {
        return new TemplateSlot(id, type, group, context, agentName, description, capacityChars, box);
    }
}
