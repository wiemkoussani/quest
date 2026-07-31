package com.africinvest.erp.agentic.model.fund;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FundMainTermsModelDTO {
    // fund details
    // Identity / display
    private String fundName;
    // Core filtering fields
    private String fundStatus;
    private String fundType;
    private String currency;
    private Set<String> fundOwners;
    private Date inceptionDate;

    // fund main terms
    // Key persons
    private List<String> keyPerson;

    private String timeCommitmentKeyPerson;

    // Committees
    private List<String> acComposition;

    private List<String> icComposition;

    // Investment strategy
    private String targetCompanyProfile;

    private String investmentRange;

    // Risk & policies
    private String riskManagement;

    private String coInvestmentPolicy;

    private String crossInvestmentPolicy;

    // Management activities
    private String otherActivitiesManager;

    private String followOnFunds;

    // Financial / operational
    private String fundExpenses;

    // Notes
    private String observations;

    public FundMainTermsModelDTO() {
        this.keyPerson = new ArrayList<>();
        this.acComposition = new ArrayList<>();
        this.icComposition = new ArrayList<>();
    }
}