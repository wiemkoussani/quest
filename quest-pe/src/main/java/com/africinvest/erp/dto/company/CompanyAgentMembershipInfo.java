package com.africinvest.erp.dto.company;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Committee member details including name, representation, and tenure information.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompanyAgentMembershipInfo {
    private String name;
    private String representing;
    private String type;
    private String startDate;
    private String endDate;
    private Boolean independent;
}
