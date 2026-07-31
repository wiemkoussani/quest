package com.africinvest.erp.agentic.model.fund;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO for Fund Dates information displayed in the edit fund interface.
 * Contains comprehensive fund lifecycle dates including closing dates, period dates, 
 * and related text descriptions.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Deprecated
public class FundDatesInfoDto {
    
    // Basic Information
    private String fundName;
    
    // Fund Life Cycle Dates
    private String inceptionDate;
    private String incorporationDate;
    private String constitutionDate;
    
    // Closing Dates
    private String firstClosingDate;
    private String lastClosingDate;
    
    // Commitment Period
    private String endOfCommitmentPeriodDate;
    private String endOfCommitmentPeriodDesc;
    
    // Follow-on Period
    private String endOfFollowonPeriodDate;
    private String endOfFollowonPeriodDesc;
    
    // Fund Term
    private String fundTermDate;
    private String fundTermDesc;
    
    // Subscription & Liquidation
    private String lastSubscriptionDate;
    private String preLiquidationOpeningDate;
    
    // Auto-calculated or Manually Set
    private String eighteenMonthsAfterIncorporationDate;
    
    // Deprecated/Alternative
    private String afterConstitutionDate;
}
