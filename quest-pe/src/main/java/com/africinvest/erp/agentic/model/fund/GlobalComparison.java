package com.africinvest.erp.agentic.model.fund;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * Nested class for global comparison summary
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
public class GlobalComparison {
    // Size comparison
    private String sizeComparison; // Which fund is larger and by how much

    // Portfolio maturity comparison
    private String portfolioMaturityComparison; // Based on number of companies and exits

    // Investment activity comparison
    private String investmentActivityComparison; // Based on total invested and average ticket

    // Capital efficiency comparison
    private String capitalEfficiencyComparison; // Based on capital invested vs companies

    // Risk profile comparison
    private String riskProfileComparison; // Based on co-investment and cross-investment policies

    // Strategic focus comparison
    private String strategicFocusComparison; // Based on hurdlerate and carried interest

    // Key strengths of fund 1
    private String fund1KeyStrengths;

    // Key strengths of fund 2
    private String fund2KeyStrengths;

    // Recommendations
    private String recommendations;

    // Overall assessment
    private String overallAssessment;
}
