package com.africinvest.erp.agentic.model.investor;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FundChartPerformanceModelDTO {
    private int year;
    private String fundShortName;
    private double distributedCapital;
    private double residualValue;
    private double totalContribution;
}
