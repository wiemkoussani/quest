package com.africinvest.erp.agentic.model.investor;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class FundPerformanceModelDTO {
    private int year;
    private String fundShortName;
    private String currency;
    private double investorCommitments;
    private double paidInCapital;
    private double fundSize;
    private double distributedCapital;
    private double uncalledCapital;
    private float paidInPercentage;
    private float heldPercentage;
    private Double residualValue;
    private double dpi;
    private double rvpi;
    private double tvpi;
    private Double netIRR;
    private Double grossIRR;
}
