package com.africinvest.erp.dto.fund;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO for Fund Contacts information displayed in the edit fund interface.
 * Provides a simplified view of all contact categories for a fund.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FundContactsSimplifiedDto {
    
    private String fundName;
    private String investorName;
    private String investorVehicleName;
    
    // Contact Categories
    private List<String> advisoryCommitteeMembers;
    private List<String> administrationContacts;
    private List<String> capitalCallsContacts;
    private List<String> fundRaisingContacts;
    private List<String> monitoringContacts;
    private List<String> proxyAcMembers;
    private List<String> signatories;
    private List<String> legalContacts;
    
    // Summary Counts
    private int totalContacts;
    private int acMemberCount;
    private int administrationCount;
    private int capitalCallsCount;
    private int fundRaisingCount;
    private int monitoringCount;
    private int proxyAcCount;
    private int signatoryCount;
    private int legalCount;
}
