package com.africinvest.erp.agentic.model.fund;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;
import java.util.Set;

@Getter
@Setter
public class FundDetailsModelDTO {

    // Basic information
    private String fundName;
    // Ownership
    private Set<String> fundOwners;
    private Date inceptionDate;

    // Financial information
    private Double totalCommitment;
    private String currency;

    // Region information
    private List<String> regions;
    private String regionDescription;

    // Legal & structure
    private String fundJuridiction;
    private String legalForm;
    private String incorporationNumber;
    private String descriptionLegalForm;

    // Related entities
    private List<String> legalRepresentatives;
    private List<String> managementCompanies;
    private List<String> placementAgents;



    // Documentation
    private String sharepointLink;

    // Classification
    private String fundType;
    private String fundStatus;

    // Contact / address
    private String fullAddress;

    // Service providers
    private String auditor;
    private String administrator;
    private String legalCounsel;

    // Team / communication
    private String teamEmail;

    // Banking
    private String bankAccount;

    private Double amount;
    private Date firstClosingDate;
    private Date endOfCommitmentPeriodDate;
    private Date endOfFollowonPeriodDate;
    private Date fundTermDate;
    private String coInvestmentPolicy;
    private String crossInvestmentPolicy;

    private String hurdleRate;
    private String carriedInterestArrangement;
    private String capOnOrganisationalExpenses;
    private String capOnFundExpenses;

}
