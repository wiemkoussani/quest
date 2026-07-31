package com.africinvest.erp.dto.company;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Shareholder information including ownership percentage and share counts.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompanyAgentShareholderInfo {
    private String name;
    private Double holdPercentage;
    private Double expectedPercentage;
    private Long sharesCount;
    private String type;
}
