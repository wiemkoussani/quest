package com.africinvest.erp.dto.checklist;

import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.enumerations.ClearanceEnum;
import com.africinvest.erp.enumerations.EnvironmentalClassificationEnum;
import com.africinvest.erp.enumerations.GovernanceClassificationEnum;
import com.africinvest.erp.enumerations.KYCRiskLevelEnum;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ComplianceCheckListDto {

  private boolean alterable;

  private Long id;

  /**** conflicts Of Interests ****/
  private CheckListItemDto conflictsOfInterestsWithOtherFundsUnderManagement;

  private CheckListItemDto conflictsOfInterestsWithOtherInvesteeCompanies;

  private CheckListItemDto conflictsOfInterestsWithMembersOfTheStaff;

  private CheckListItemDto conflictsOfInterestsWithLPsOfFundsUnderManagement;

  private CheckListItemDto conflictsOfInterestsWithOther;

  /****** Compliance / Risk assessment *****/

  private KYCRiskLevelEnum kycRisk;

  private CheckListItemDto wasAnInternetResearchMade;

  private CheckListItemDto wasWorldComplianceResearchMade;

  private CheckListItemDto complianceRiskAssessmentWithReputationOfSponsors;

  private CheckListItemDto complianceRiskAssessmentWithReputationOfManagers;

  private CheckListItemDto complianceRiskAssessmentWithProperIdentification;

  private CheckListItemDto complianceRiskAssessmentWithExistenceOfPEP;

  private CheckListItemDto complianceRiskAssessmentWithOther;

  /**** Conflict of interests management *********/

  private String elaborateOnNatureOfPotentialConflictsOfInterest;

  private String proposedWaysToDealWithPotentialConflictOfInterests;

  /****** Compliance Issues ****/

  private String nameOfUBOsOwningMoreThan10PercentOfCapital;

  private String findingsAboutCompany;

  private String findingsAboutPromoterAndUBOs;

  private String findingsAboutAffiliatedParties;

  private String reputationalKYCIssues;

  private String pepIssues;

  private String complianceIssuesMustBeAddressedBeforeTheFinalClearance;

  private String complianceIssuesClearance;

  private Long complianceIssuesDate;

  private String foudingPartnerName;

  private String shouldBeSubmittedToComplianceOfficer;

  /***** Fund Limits *****/

  private String whatAreTheFundCountryLimits;

  private String whatIsTheFundSectorLimit;

  private String whatAreTheFundMinimumAndMaximumTickets;

  private String maximumAllowedPercentForSingleInvestmentPerTotalFundsSize;

  private String whatAreTheRulesForCoCrossInvestmentForTheFund;

  private String doesInvestmentImplyDirectlyOrIndirectlyAnyProhibitedActivity;

  private EnvironmentalClassificationEnum environmentalClassification;

  private GovernanceClassificationEnum governanceClassification;

  /****** Clearance ******/
  private String foundingPartnerName;

  private Boolean hasComplianceDeptBeenNotified = Boolean.valueOf(false);

  private Boolean isClearanceFromComplianceOfficerNeeded = Boolean.valueOf(false);

  private String clearanceMustBeAddressedBeforeTheFinalClearance;

  private Long clearanceDate;

  private String complianceOfficerName;

  private ClearanceEnum clearance;

  private String investmentOfficerName;

  private List<DocumentDto> documents = new ArrayList<DocumentDto>();
}
