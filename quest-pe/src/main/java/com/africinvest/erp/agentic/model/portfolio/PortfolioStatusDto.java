package com.africinvest.erp.agentic.model.portfolio;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Portfolio Status DTO for tracking deal and company status within a portfolio.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PortfolioStatusDto {
    private String dealName;
    private String status;
    private String companyStatus;
    private Boolean isActivePortfolio;
}
