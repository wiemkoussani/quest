package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.enumerations.ClearanceEnum;
import com.africinvest.erp.enumerations.EnvironmentalClassificationEnum;
import com.africinvest.erp.enumerations.GovernanceClassificationEnum;
import com.africinvest.erp.enumerations.KYCRiskLevelEnum;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class ComplianceCheckList extends CheckList {

  /**** conflicts Of Interests ****/
  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem conflictsOfInterestsWithOtherFundsUnderManagement;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem conflictsOfInterestsWithOtherInvesteeCompanies;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem conflictsOfInterestsWithMembersOfTheStaff;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem conflictsOfInterestsWithLPsOfFundsUnderManagement;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem conflictsOfInterestsWithOther;

  /****** Compliance / Risk assessment *****/
  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private KYCRiskLevelEnum kycRisk;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem wasAnInternetResearchMade;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem wasWorldComplianceResearchMade;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem complianceRiskAssessmentWithReputationOfSponsors;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem complianceRiskAssessmentWithReputationOfManagers;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem complianceRiskAssessmentWithProperIdentification;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem complianceRiskAssessmentWithExistenceOfPEP;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem complianceRiskAssessmentWithOther;

  /**** Conflict of interests management *********/
  @Column
  private String elaborateOnNatureOfPotentialConflictsOfInterest;

  @Column
  private String proposedWaysToDealWithPotentialConflictOfInterests;

  /****** Compliance Issues ****/
  @Column
  private String nameOfUBOsOwningMoreThan10PercentOfCapital;

  @Column
  private String findingsAboutCompany;

  @Column
  private String findingsAboutPromoterAndUBOs;

  @Column
  private String findingsAboutAffiliatedParties;

  @Column
  private String reputationalKYCIssues;

  @Column
  private String pepIssues;

  @Column
  private String complianceIssuesMustBeAddressedBeforeTheFinalClearance;

  @Column
  private String complianceIssuesClearance;

  @Column
  private Date complianceIssuesDate;

  @Column
  private String foudingPartnerName;

  @Column
  private String shouldBeSubmittedToComplianceOfficer;

  /***** Fund Limits *****/
  @Column
  private String whatAreTheFundCountryLimits;

  @Column
  private String whatIsTheFundSectorLimit;

  @Column
  private String whatAreTheFundMinimumAndMaximumTickets;

  @Column
  private String maximumAllowedPercentForSingleInvestmentPerTotalFundsSize;

  @Column
  private String whatAreTheRulesForCoCrossInvestmentForTheFund;

  @Column
  private String doesInvestmentImplyDirectlyOrIndirectlyAnyProhibitedActivity;

  @Column
  private EnvironmentalClassificationEnum environmentalClassification;

  @Column
  private GovernanceClassificationEnum governanceClassification;

  /****** Clearance ******/
  @Column
  private String foundingPartnerName;

  @Column
  private Boolean hasComplianceDeptBeenNotified;

  @Column
  private Boolean isClearanceFromComplianceOfficerNeeded;

  @Column
  private String clearanceMustBeAddressedBeforeTheFinalClearance;

  @Column
  private Date clearanceDate;

  @Column
  private String complianceOfficerName;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private ClearanceEnum clearance;

  @Column
  private String investmentOfficerName;

  @OneToMany
  private List<Document> documents;

  public ComplianceCheckList() {
    this.documents = new ArrayList<Document>();
  }

}
