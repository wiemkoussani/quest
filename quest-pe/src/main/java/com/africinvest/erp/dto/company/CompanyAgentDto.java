package com.africinvest.erp.dto.company;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * This DTO is specifically designed for the CompanyAgent to provide a comprehensive view of a company.
 * It includes general information, financial highlights, shareholders, and committee members.   
 * All nested entities are flattened to Strings so the LLM can read them directly.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompanyAgentDto {

    private Long id;
    private String name;
    private String shortName;
    private List<CompanyAgentSectorInfo> companySector;
    private List<CompanyAgentOwnerInfo> companyOwners;
    private String companyType;
    private String currency;
    private String businessDescription;
    private String description;
    private String website;
    private String status;
    private String dynamicStatus;
    private String dateOfStartOfActivity;
    private String closingDate;
    private Long numberOfEmployees;

    private List<CompanyAgentCommitteeMemberInfo> committeeMembers;

    private CompanyAgentAddressInfo fullAddress;
}
