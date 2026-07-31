package com.africinvest.erp.agentic.model.investor;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class FundShareholdingModelDTO {

    private String fundName;
    private String fundShortName;

    private String investorName;
    private String investorVehicleName;

    private Date closingDate;
    private String closingType;

    private double commitment;
    private double commitmentPortion;

    private double totalCommitment;
    private float totalCommitmentPortion;
    private float totalCommitmentPortionWithinFund;

    private double paidIn;
    private double distributed;
    private double residualValue;
    private Date residualValueDate;

    private double dpi;
    private double rvpi;
    private double tvpi;

    private double totalDrawn;
    private double totalRemaining;
}