package com.africinvest.erp.dto.company;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Committee member entry containing member type and list of memberships.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompanyAgentCommitteeMemberInfo {
    private String memberType;
    private List<CompanyAgentMembershipInfo> memberships;
}
