package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.domain.document.Document;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table
@Getter
@Setter
public class SigingCheckList extends CheckList {

  /*** 1. Check List ****/
  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem complianceCheckList;

  /*** Due Diligence Documents1 ****/
  // Company
  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem ddRequestList;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem certificateOfIncorporation;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem certificateOfNonBankruptcy;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem bylaws;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem shareholdersRegisterAndHistoryOfCapitalChanges;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem certificateOfGoodStanding;

  // @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  // private CheckListItem socialSecurityRegistration;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem taxRegistration;

  // @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  // private CheckListItem customsCertificate;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem certificateFromAPI;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem existingShareholdersAgreement;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem regulatoryLicenses;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem minutesOfTheConstitutiveFirstShareholdersMeeting;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem minutesOfOrdinaryGeneralMeetingsForTheLastTreeYears;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem minutesOfExtraordinaryGeneralMeetingsForTheLastTreeYears;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem boardMinutesForTheLastTreeYears;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem materialCommercialAgreements;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem materialFinancingAgreement;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem signedAuditorsReportsForTheLastTreeYears;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem externalLegalAndFinancialDDReport;

  // Subsidiaries

  /***** Transaction Documents *****/
  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem nda;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem termSheetLetterOfIntent;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem investmentAgreement;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem shareholdersAgreement;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem shareSubscriptionAgreement;

  // @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  // private CheckListItem convertibleBondsAgreement;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem shareholderLoanAgreement;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem sharePurchaseAgreement;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem assetsAndLiabilityGuaranteeIndemnityAgreement;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem putOptionAgreement;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem sharePledgeAgreement;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem proxiesAndPowerOfAttorneyForSigningParties;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem otherImportantAgreement;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem legalOpinionCoveringRepatriationOfProceedsOfTheInvestment;

  /******** Authorizations– Fund Documents *******/
  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem screeningMemo;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem investmentProposal;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem investmentCommitteeMinutesApprovingTheInvestment;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem investmentDecisionAndAuthorization;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem minutesOfTheBoardOfDirectorsOfTheFund;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem approvalOfTheAdvisoryCommitteeInCaseOfConflictOfInterest;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem emailOfApprovalOfLegalDepartmentOnfinalWordVersions;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem conformityWithTermSheetAndICApproval;

  /**** E&S ****/
  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem eAndSQuestionnaireAndDDReport;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem corporateGovernanceQuestionnaire;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem cppQuestionnaire;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem esgDDReport;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem esgRequirementsAnnex;

  /**** Follow-up ****/
  // @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  // private CheckListItem certificateOfCapitalImportationForEachDisbursement;

  // @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  // private CheckListItem otherRegulatoryAuthorizations;

  // @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  // private CheckListItem bylawsArticlesOfAssociationPostInvestment;

  // @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  // private CheckListItem shareholdersRegistryAndLedgerPostInvestment;

  // @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  // private CheckListItem
  // listOfBoardMeetingsAndShareholdersMeetingsForThePreviousYear;

  // @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  // private CheckListItem minutesBoardOfDirectorsMeetingsForThePreviousYear;

  // @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  // private CheckListItem
  // extraordinaryAndOrdinaryShareholdersForThePreviousYear;

  // @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  // private CheckListItem
  // materialCorrespondenceWithTheSponsorCompanyRegulatory;

  // @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  // private CheckListItem materialCommercialContractsPostInvestment;

  // @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  // private CheckListItem
  // materialAcquisitionsAndGroupRestructuringPostInvestment;

  // @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  // private CheckListItem auditedAnnualFinancialStatementsAndAuditorsReport;

  // @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  // private CheckListItem newSubsidiariesCreated;

  /**
   * Compliance
   **/
  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem integrityDueDiligenceQuestionnaire;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem riskAssessment;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem harmfulTaxRegime;

  /**
   * KYC Documents
   **/
  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem kycFormForALegalEntity;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem certificateOfIncorporationPostInvestment;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem copyOfTheMemorandumOrArticlesOfAssociationOfTheCompany;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem copyOfTheLatestAuditedReport;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem theOwnershipStructureOfTheCompanySigned;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem aChartThatDescribesTheLegalStructureOfTheProject;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem certificateOfIncorporationOfEachLegalEntityHolding;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem copyOfTheWrittenAuthorization;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem theUltimateBeneficiaryOwners;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem theLegalRepresentatives;

  @OneToMany
  private List<Document> documents;

  public SigingCheckList() {
    this.documents = new ArrayList<Document>();
  }

}
