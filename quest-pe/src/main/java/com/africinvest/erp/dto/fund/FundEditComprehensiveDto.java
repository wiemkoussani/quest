package com.africinvest.erp.dto.fund;

import com.africinvest.erp.agentic.model.fund.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO for Comprehensive Edit Fund Information.
 * Combines all edit fund sections: profile, main terms, fees, dates, overlaps, and fiscal data.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FundEditComprehensiveDto {
    
    private String fundName;
    private FundProfileInfoDto profileInfo;
    private FundMainTermsDto mainTerms;
    private FundFeesInfoDto feesInfo;
    private FundDatesInfoDto datesInfo;
    private FundOverlapInfoDto overlapInfo;
    private FundFiscalDataDto fiscalData;
}
