package com.africinvest.erp.dto.monitoring;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Per-article signal extracted by Stage 1 of the monitoring pipeline.
 * Included in MonitoringResponseDTO so the frontend can build the alert feed
 * without an extra API call.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class ArticleSignalDTO {

    /** Main company or fund name extracted from the article. */
    private String entity;

    /**
     * One of: JV, IPO, Acquisition, Fundraising, Regulatory, Earnings,
     * Debt, Restructuring, Divestiture, Litigation, Personnel, Macro,
     * Credit, Infrastructure, Other
     */
    private String eventType;

    /**
     * One of: official_pr, mainstream, trade_press,
     * regulatory_filing, analyst_note, other
     */
    private String sourceType;

    /** PE implication: risk | opportunity | neutral. */
    private String peRelevance;

    /** Deal value in USD, null when not mentioned. */
    private Long dealSizeUsd;

    /** Other company/entity involved, null when absent. */
    private String counterparty;

    /** Verbatim figures extracted from the article, JSON array as string. */
    private String extractedFigures;

    /** Single-sentence most important factual point from the article. */
    private String keySignal;
}
