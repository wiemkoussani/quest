package com.africinvest.erp.agentic.model.investor;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
@Getter
@Setter

public class InvestorOverviewModelDTO {
    private String cutOffDate;
    private String investorName;
    private double committed;
    private double paidIn;
    private double distributed;
    private double nbOfCompanies;
    private double nbOfCurrentCompanies;
    private double totalInvested;
    private double realizedProceeds;
    private double fmvRemaining;
    private float overallGrossMultiple;
    private double overallCapitalGain;
    private float grossMultipleOfExits;
}
