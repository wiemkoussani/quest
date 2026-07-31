package com.africinvest.erp.agentic.model.fund;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.Set;

@Getter
@Setter
public class FundDatesModelDTO {
    // fund details
    // Identity / display
    private String fundName;
    // Core filtering fields
    private String fundStatus;
    private String fundType;
    private String currency;
    private Set<String> fundOwners;


    // Fund lifecycle dates
    private Date firstClosingDate;
    private Date lastClosingDate;

    private Date inceptionDate;
    private Date constitutionDate;

    // Commitment period
    private Date endOfCommitmentPeriodDate;
    private String endOfCommitmentPeriodText;

    // Follow-on period
    private Date endOfFollowonPeriodDate;
    private String endOfFollowonPeriodText;

    // Fund term
    private Date fundTermDate;
    private String fundTermText;

    // Subscription & liquidation
    private Date lastSubscriptionDate;
    private Date preLiquidationOpeningDate;

    // Derived milestone
    private Date afterConstitutionDate;
}