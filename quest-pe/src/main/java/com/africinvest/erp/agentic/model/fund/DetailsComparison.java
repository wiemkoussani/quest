package com.africinvest.erp.agentic.model.fund;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * Nested class for details comparison
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
public class DetailsComparison {
    private String fund1Name;
    private String fund2Name;

    // Fund Type
    private String fund1Type;
    private String fund2Type;

    // Fund Status
    private String fund1Status;
    private String fund2Status;

    // Target Amount
    private Double fund1Amount;
    private Double fund2Amount;
    private String currencyFund1;
    private String currencyFund2;

    // Key Dates
    private String fund1FirstClosing;
    private String fund2FirstClosing;

    private String fund1CommitmentEnd;
    private String fund2CommitmentEnd;

    private String fund1FollowonEnd;
    private String fund2FollowonEnd;

    private String fund1TermDate;
    private String fund2TermDate;

    // Investment Strategy
    private String fund1CoInvestmentPolicy;
    private String fund2CoInvestmentPolicy;

    private String fund1CrossInvestmentPolicy;
    private String fund2CrossInvestmentPolicy;

    // Performance Metrics
    private String fund1HurdleRate;
    private String fund2HurdleRate;

    private String fund1CarriedInterest;
    private String fund2CarriedInterest;

    // Constraints and Limits
    private String fund1CapOnFundExpenses;
    private String fund2CapOnFundExpenses;

    private String fund1CapOnOrgExpenses;
    private String fund2CapOnOrgExpenses;
}
