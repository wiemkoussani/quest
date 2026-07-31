package com.africinvest.erp.dto.monitoring;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * One row in a company's monitoring history list — metadata only, no report body.
 * Fetch GET /erp/monitoring/history/{id} for the full detail.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class MonitoringReportHistorySummaryDTO {

    private Long id;
    private String companyName;

    /** ISO-8601 string, not LocalDateTime — this app serializes dates as timestamp arrays otherwise (write-dates-as-timestamps=true). */
    private String generatedAt;
    private String riskLevel;
    private Integer signalCount;
    private Integer stressSignalCount;
    private Integer riskAlertCount;
    private Integer oppAlertCount;
    private boolean partial;
}
