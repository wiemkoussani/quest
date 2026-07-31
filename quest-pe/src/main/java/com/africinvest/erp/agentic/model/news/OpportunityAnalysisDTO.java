package com.africinvest.erp.agentic.model.news;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for opportunity analysis results from news articles.
 * Contains identified investment opportunities, growth signals, and strategic initiatives.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OpportunityAnalysisDTO {

    private String opportunityTitle;
    private String description;
    private String category;  // e.g., "Market Expansion", "Partnership", "Fundraising", "Product Launch"
    
    private Float impactPotential;  // Score from 0.0 to 1.0
    private Float relevanceScore;   // Relevance to the target company

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime identifiedAt;

    private List<String> supportingArticles;  // URLs of articles supporting this opportunity
    private List<String> keyIndicators;       // Specific indicators (e.g., "Revenue growth 20%", "Market size $2B")

    private String sentiment;  // "positive", "neutral", "very_positive"
    private String actionableInsight;  // Suggested action or follow-up
}
