package com.africinvest.erp.dto.monitoring;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class MonitoringAnalysisDTO {

    private String analysis;

    private List<String> strengths;

    private List<String> weaknesses;

    private List<String> opportunities;

    private List<String> threats;

    private String riskLevel;

    private String confidenceExplanation;
}
