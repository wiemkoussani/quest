package com.africinvest.erp.agentic.model.news;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for risk and anomaly analysis results from news articles.
 * Contains identified risks, negative developments, regulatory issues, and anomalies.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiskAnalysisDTO {

    private String riskTitle;
    private String description;
    private String riskCategory;  // e.g., "Regulatory", "Financial", "Operational", "Reputational", "Legal"
    
    private String severityLevel;  // "critical", "high", "medium", "low"
    private Float anomalyScore;    // Score from 0.0 to 1.0 indicating how anomalous/concerning
    private Float relevanceScore;  // Relevance to the target company

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime detectedAt;

    private List<String> supportingArticles;  // URLs of articles supporting this risk
    private List<String> affectedAreas;       // Business areas impacted (e.g., "Operations", "Revenue", "Compliance")

    private String sentiment;  // "negative", "neutral", "very_negative"
    private String mitigationSuggestion;  // Suggested mitigation or monitoring approach
    private String monitoringFrequency;   // "continuous", "weekly", "monthly", "as_needed"
}
