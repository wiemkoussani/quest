package com.africinvest.erp.agentic.reporting.model;

import java.io.Serializable;

/**
 * Where a mark sits on its slide, for the faithful-render review overlay.
 *
 * <p>{@code slide} is the zero-based slide/page index. {@code x}, {@code y},
 * {@code w}, {@code h} are the mark's bounding box as fractions (0–1) of the slide
 * width/height — resolution-independent, so the frontend can position a pin as a
 * percentage over the rendered slide image regardless of how large it is displayed.
 *
 * <p>Purely presentational: it rides along on a {@link TemplateMark} for Phase 1
 * review and is ignored by the Phase 2 fill (which addresses boxes by structural id).
 */
public record MarkBox(
        int slide,
        double x,
        double y,
        double w,
        double h
) implements Serializable {}
