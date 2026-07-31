package com.africinvest.erp.dto.ai.reporting;

import java.io.Serializable;
import java.util.List;

/**
 * One chart's series, returned with the fill result so the web preview can render it
 * live (e.g. with chart.js). The downloaded document already carries the chart as a
 * native picture; this is the same grounded data for the on-screen preview.
 *
 * <p>{@code location} matches the filled box's structural id; {@code kind} is the chart
 * kind ({@code PIE}); {@code labels} and {@code values} are positionally aligned.
 */
public record ChartSeries(
        String location,
        String kind,
        List<String> labels,
        List<Double> values
) implements Serializable {}
