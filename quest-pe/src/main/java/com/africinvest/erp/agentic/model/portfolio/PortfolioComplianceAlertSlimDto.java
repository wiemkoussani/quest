package com.africinvest.erp.agentic.model.portfolio;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@Getter
@Setter
@AllArgsConstructor
public class PortfolioComplianceAlertSlimDto {
    private String name;
    private String scope;
    private String ruleOfActivation;
    private String assignees;
    private String description;
    private String severity;

    public PortfolioComplianceAlertSlimDto() {
    }
}
