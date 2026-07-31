package com.africinvest.erp.agentic.model.fund;


import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.Set;

@Getter
@Setter
public class FundFeesModelDTO {
    // fund details
    // Identity / display
    private String fundName;
    // Core filtering fields
    private String fundStatus;
    private String fundType;
    private String currency;
    private Set<String> fundOwners;
    private Date inceptionDate;


    // Management fees
    private String mgtFeesCommitmentPeriod;

    private String mgtFeesPostCommitmentPeriod;

    // Expense caps
    private String capOnFundExpenses;

    private String capOnOrganisationalExpenses;

    private String capOnBrokenDealFees;

    // Performance & returns
    private String hurdleRate;

    private String lpLgSplitPercent;

    private String carriedInterestArrangement;

    // Unit information
    private Double shareValuePerUnit;
}