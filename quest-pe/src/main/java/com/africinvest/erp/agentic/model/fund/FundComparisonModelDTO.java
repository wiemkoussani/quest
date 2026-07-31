package com.africinvest.erp.agentic.model.fund;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;



/**
 * Data Transfer Object for fund comparison.
 * Contains detailed comparison of two funds including basic details, metrics, and global analysis.
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
public class FundComparisonModelDTO {

    /**
     * Details comparison between the two funds
     */
    private DetailsComparison detailsComparison;

    /**
     * Metrics comparison between the two funds
     */
    private MetricsComparison metricsComparison;

    /**
     * Global comparison summary and key insights
     */
    private GlobalComparison globalComparison;

}
