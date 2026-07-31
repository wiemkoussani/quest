package com.africinvest.erp.agentic.reporting.model;

import java.io.Serializable;

/**
 * One {@code (label, number)} pair of a chart dataset — e.g. a shareholder and its
 * ownership percentage. Datasets are built deterministically in code from the domain
 * tools (never by the model), so a chart only ever plots real, grounded figures.
 */
public record DataPoint(String label, double value) implements Serializable {}
