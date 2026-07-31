package com.africinvest.erp.agentic.model.fund;

import com.africinvest.erp.dto.fund.FundCompaniesMetricsDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO for Fund Fiscal Data displayed in the edit fund interface.
 * Contains financial metrics, commitment data, and portfolio metrics.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Deprecated
public class FundFiscalDataDto {
    
    private String fundName;
    private Double targetAmount;
    private Double totalCommitment;
    private String lpLgSplitPercent;
    private Double totalCompaniesNumber;
    private Double companiesInPortfolio;
    private Double shareValuePerUnit;
    private FundCompaniesMetricsDto metricsData;
}
