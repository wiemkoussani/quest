package com.africinvest.erp.agentic.model.fund;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO for Fund Overlap information displayed in the edit fund interface.
 * Contains information about overlapping funds and follow-on funds.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Deprecated
public class FundOverlapInfoDto {
    
    private String fundName;
    private String followOnFunds;
    private List<String> overlappingFunds;
    private int overlappingFundsCount;
}
