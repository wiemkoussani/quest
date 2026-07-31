package com.africinvest.erp.agentic.model.fund;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO for Fund Profile information displayed in the edit fund interface.
 * Contains comprehensive fund details including currency, region, type, ownership, 
 * legal information, team contacts, and bank account details.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Deprecated
public class FundProfileInfoDto {
    
    // Basic Information
    private String fundName;
    private String shortName;
    private String fundType;
    private String fundStatus;
    private String currency;
    
    // Location & Jurisdiction
    private String region;
    private String regionDescription;
    private String address;
    private String juridiction;
    
    // Dates
    private String inceptionDate;
    
    // Ownership & Management
    private String fundOwner;
    private String administrator;
    private String auditor;
    private String legalCounsel;
    
    // Legal Information
    private String legalForm;
    private String legalFormDescription;
    private String incorporationNumber;
    private List<String> legalRepresentatives;
    
    // Related Entities
    private List<String> managementCompany;
    private String placementAgent;
    
    // Total Commitments
    private Double totalCommitments;
    
    // SharePoint Link
    private String sharepointLink;
    
    // Team Information
    private String teamName;
    private String teamEmail;
    private String teamContact;
    
    // Bank Account Information
    private String bankAccountNumber;
    private String bankName;
    private String bankCountry;
    private String bankCurrency;
    private String bankIban;
    private String bankSwift;
}
