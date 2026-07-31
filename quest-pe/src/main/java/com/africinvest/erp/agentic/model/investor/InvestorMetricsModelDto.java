package com.africinvest.erp.agentic.model.investor;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class InvestorMetricsModelDto {
    private String investorName;
    private double companiesNumber;
    private double currentCompaniesNumber;
    private double exitedCompaniesNumber;
    private double totalInvested;
    private double fmvRemaining;
    private double realizedProceeds;
    private double overallCapitalGain;
    private float overallGrossMultiple;
    private float grossMultipleOfExits;
    private double dpi;
    private double rvpi;
    private double tvpi;
    private double netIrr;
}
