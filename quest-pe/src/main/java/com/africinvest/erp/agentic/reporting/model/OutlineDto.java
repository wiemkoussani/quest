package com.africinvest.erp.agentic.reporting.model;

import java.io.Serializable;
import java.util.List;

/**
 * @param subject the STABLE grounding subject — the original user request the outline was built for.
 *                Report generation grounds its data on this, NOT on {@link #title}, because the title
 *                is free-form LLM text that can drift to the wrong entity (e.g. naming a fund's
 *                management company instead of the fund). Round-tripped through the frontend so the
 *                generate step re-resolves the same entity the outline did. May be null on legacy
 *                payloads, in which case generation falls back to the title.
 */
public record OutlineDto(
        String subject,
        String title,
        List<ReportSection> sections
) implements Serializable {

    /** Backward-compatible constructor for call sites (and payloads) without a grounding subject. */
    public OutlineDto(String title, List<ReportSection> sections) {
        this(null, title, sections);
    }
}
