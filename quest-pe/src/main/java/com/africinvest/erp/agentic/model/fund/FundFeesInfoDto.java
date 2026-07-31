package com.africinvest.erp.agentic.model.fund;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO for Fund Fees information displayed in the edit fund interface.
 * Contains comprehensive management fees, expense caps, and financial arrangement details.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Deprecated
public class FundFeesInfoDto {
    
    // Basic Fund Information
    private String fundName;
    
    // Management Fees - General
    private String managementFees;
    
    // Management Fees - By Period
    private String mgtFeesCommitmentPeriod;
    private String mgtFeesPostCommitmentPeriod;
    private String mgtFeesInvestingPeriod;
    private String mgtFeesDivestingPeriod;
    
    // Expense Caps
    private String capOnFundExpenses;
    private String capOnOrganisationalExpenses;
    private String capOnBrokenDealFees;
    
    // Fund Expenses
    private String fundExpenses;
    private String offeringAndOrganizationalExpenses;
    
    // Performance Metrics
    private Double hurdleRatePct;
    private Double lpGpSplitPct;
    
    // Arrangements
    private String carriedInterestArrangement;
    private Double shareValuePerUnit;
}
