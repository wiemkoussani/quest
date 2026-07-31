package com.africinvest.erp.agentic.reporting.model;

import java.io.Serializable;
import java.util.List;

/**
 * A resolved chart to draw into one template location during Phase 2 fill.
 *
 * <p>{@code location} is the parser-owned structural id of the box/region the chart
 * is rendered into (e.g. {@code slide[1]/region[..]} or {@code slide[1]/shape[4]}).
 * {@code chartKind} is the deterministic, user-chosen kind ({@code PIE}). {@code box}
 * is the on-slide region (presentational). {@code data} is the grounded series — built
 * in code, so the chart never plots a model-produced number.
 */
public record ChartPlacement(
        String location,
        String chartKind,
        MarkBox box,
        List<DataPoint> data
) implements Serializable {}
