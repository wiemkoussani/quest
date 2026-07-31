package com.africinvest.erp.agentic.model.fund;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO for Fund Main Terms information displayed in the edit fund interface.
 * Contains commitment periods, fund duration, investment range, team composition,
 * and comprehensive investment strategy details.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Deprecated
public class FundMainTermsDto {
    
    // Basic Fund Information
    private String fundName;
    private Double targetAmount;
    
    // Commitment & Fund Duration
    private String commitmentPeriod;
    private String endOfCommitmentPeriodDate;
    private String endOfCommitmentPeriodText;
    private String endOfFollowonPeriodDate;
    private String endOfFollowonPeriodText;
    private String fundTermDate;
    private String fundTermText;
    
    // Investment Parameters
    private String investmentRange;
    private String investmentPeriodCriteria;
    private String targetCompaniesProfile;
    
    // Performance & Risk
    private String hurdleRate;
    private String carriedInterestArrangement;
    private String riskManagement;
    
    // Investment Policies
    private String coInvestmentPolicy;
    private String crossInvestmentPolicy;
    
    // Team Composition
    private List<String> keyPersons;
    private String timeCommitmentKeyPersons;
    private List<String> advisoryCommitteeComposition;
    private List<String> investmentCommitteeComposition;
    
    // Fund Management
    private String otherActivitiesOfManager;
    private String followOnFunds;
    private String fundExpenses;
    
    // Additional Information
    private String observations;
}
