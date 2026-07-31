package com.africinvest.erp.dto.monitoring;

import com.africinvest.erp.agentic.model.news.ArticleResultDTO;
import com.africinvest.erp.service.monitoring.Alert;
import com.africinvest.erp.dto.monitoring.ArticleSignalDTO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Full response for the GET /erp/companies/{companyName}/intelligence-monitoring endpoint.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class MonitoringResponseDTO {

    /** Company name. */
    private String company;

    /** ISO-8601 timestamp when this analysis was generated. */
    private String generatedAt;

    /** Structured LLM-generated PE analysis (Stage 2 synthesis output). */
    private MonitoringAnalysisDTO analysis;

    /** Number of signals retained after extraction. */
    private Integer signalCount;

    /** Number of signals flagged as stress signals. */
    private Integer stressSignalCount;

    /** The raw articles used as input to the analysis. */
    private List<ArticleResultDTO> sourceArticles;

    /** Per-article extracted signals used to build the alert feed. */
    private List<ArticleSignalDTO> articleSignals;

    /** Structured alerts extracted by Stage 4. */
    private List<Alert> alerts;

    /** Lookback window (in days) used to fetch source articles. */
    private Integer lookbackDays;

    /** Financial metrics snapshot — populated before the pipeline runs. */
    private String financialSnapshot;

    /** True if the report is incomplete (dropped batches, degraded analysis). */
    private boolean partial;

    /** Warnings about data quality or pipeline degradation. */
    private List<String> warnings;
}
