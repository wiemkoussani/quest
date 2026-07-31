package com.africinvest.erp.agentic.model.fund;

import com.africinvest.erp.dto.crm.ParameterModelDTO;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;
import java.util.Set;

@Getter
@Setter
public class FundProfileModelDTO {

    // Basic Information
    private String fundName;
    private String shortName;
    private String fundType;
    private String fundStatus;
    private String currency;
    // Location & Jurisdiction
    private List<String> regions;
    private String regionDescription;
    private String address;
    private String juridiction;
    private String linkToDocument;

    // Dates
    private Date inceptionDate;
    // Ownership & Management
    private Set<String> fundOwners;
    private String administrator;
    private String auditor;
    private String legalCounsel;

    // Legal Information
    private ParameterModelDTO legalForm;
    private String legalFormDescription;
    private String incorporationNumber;
    private List<String> legalRepresentative;

    // Related Entities
    private List<String> managementCompany;
    private List<String> placementAgent;
    // Total Commitments
    private double totalCommitment;

    // bank beneficiary name
    private String bankBeneficiaryName;

}
