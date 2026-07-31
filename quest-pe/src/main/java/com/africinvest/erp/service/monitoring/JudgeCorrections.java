package com.africinvest.erp.service.monitoring;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record JudgeCorrections(
        @JsonProperty("quality") String quality,
        @JsonProperty("issues") List<String> issues,
        @JsonProperty("corrected_analysis") String correctedAnalysis,
        @JsonProperty("corrected_risk_level") String correctedRiskLevel,
        @JsonProperty("corrected_risk_level_reason") String correctedRiskLevelReason,
        @JsonProperty("alerts_to_add") List<Alert> alertsToAdd,
        @JsonProperty("alerts_to_remove_indices") List<Integer> alertsToRemoveIndices,
        @JsonProperty("alerts_to_modify") List<AlertModification> alertsToModify
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record AlertModification(
            @JsonProperty("index") int index,
            @JsonProperty("severity") String severity,
            @JsonProperty("type") String type,
            @JsonProperty("category") String category,
            @JsonProperty("title") String title,
            @JsonProperty("body") String body,
            @JsonProperty("source_field") String sourceField,
            @JsonProperty("recommendation") String recommendation,
            @JsonProperty("reason") String reason
    ) {}
}
