package com.africinvest.erp.dto.checklist;

import com.africinvest.erp.dto.document.DocumentDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SigingCheckListDto {

  private boolean alterable;

  private Long id;

  /*** 1. Check List ****/

  private CheckListItemDto complianceCheckList;

  /*** Due Diligence Documents1 ****/
  // Company
  private CheckListItemDto ddRequestList;

  private CheckListItemDto certificateOfIncorporation;

  private CheckListItemDto certificateOfNonBankruptcy;

  private CheckListItemDto bylaws;

  private CheckListItemDto shareholdersRegisterAndHistoryOfCapitalChanges;

  private CheckListItemDto certificateOfGoodStanding;

  private CheckListItemDto socialSecurityRegistration;

  private CheckListItemDto taxRegistration;

  private CheckListItemDto customsCertificate;

  private CheckListItemDto certificateFromAPI;

  private CheckListItemDto existingShareholdersAgreement;

  private CheckListItemDto regulatoryLicenses;

  private CheckListItemDto minutesOfTheConstitutiveFirstShareholdersMeeting;

  private CheckListItemDto minutesOfOrdinaryGeneralMeetingsForTheLastTreeYears;

  private CheckListItemDto minutesOfExtraordinaryGeneralMeetingsForTheLastTreeYears;

  private CheckListItemDto boardMinutesForTheLastTreeYears;

  private CheckListItemDto materialCommercialAgreements;

  private CheckListItemDto materialFinancingAgreement;

  private CheckListItemDto signedAuditorsReportsForTheLastTreeYears;

  private CheckListItemDto externalLegalAndFinancialDDReport;

  // Subsidiaries

  /***** Transaction Documents *****/
  private CheckListItemDto nda;

  private CheckListItemDto termSheetLetterOfIntent;

  private CheckListItemDto investmentAgreement;

  private CheckListItemDto shareholdersAgreement;

  private CheckListItemDto shareSubscriptionAgreement;

  private CheckListItemDto shareholderLoanAgreement;

  private CheckListItemDto sharePurchaseAgreement;

  private CheckListItemDto assetsAndLiabilityGuaranteeIndemnityAgreement;

  private CheckListItemDto putOptionAgreement;

  private CheckListItemDto sharePledgeAgreement;

  private CheckListItemDto proxiesAndPowerOfAttorneyForSigningParties;

  private CheckListItemDto otherImportantAgreement;

  private CheckListItemDto legalOpinionCoveringRepatriationOfProceedsOfTheInvestment;

  /******** Authorizations– Fund Documents *******/
  private CheckListItemDto screeningMemo;

  private CheckListItemDto investmentProposal;

  private CheckListItemDto investmentCommitteeMinutesApprovingTheInvestment;

  private CheckListItemDto investmentDecisionAndAuthorization;

  private CheckListItemDto minutesOfTheBoardOfDirectorsOfTheFund;

  private CheckListItemDto approvalOfTheAdvisoryCommitteeInCaseOfConflictOfInterest;

  private CheckListItemDto emailOfApprovalOfLegalDepartmentOnfinalWordVersions;

  private CheckListItemDto conformityWithTermSheetAndICApproval;

  /**** E&S ****/
  private CheckListItemDto eAndSQuestionnaireAndDDReport;

  private CheckListItemDto corporateGovernanceQuestionnaire;

  private CheckListItemDto cppQuestionnaire;

  private CheckListItemDto esgDDReport;

  private CheckListItemDto esgRequirementsAnnex;

  /**** Follow-up ****/
  private CheckListItemDto certificateOfCapitalImportationForEachDisbursement;

  private CheckListItemDto otherRegulatoryAuthorizations;

  private CheckListItemDto certificateOfIncorporationPostInvestment;

  private CheckListItemDto bylawsArticlesOfAssociationPostInvestment;

  private CheckListItemDto shareholdersRegistryAndLedgerPostInvestment;

  private CheckListItemDto listOfBoardMeetingsAndShareholdersMeetingsForThePreviousYear;

  private CheckListItemDto minutesBoardOfDirectorsMeetingsForThePreviousYear;

  private CheckListItemDto extraordinaryAndOrdinaryShareholdersForThePreviousYear;

  private CheckListItemDto materialCorrespondenceWithTheSponsorCompanyRegulatory;

  private CheckListItemDto materialCommercialContractsPostInvestment;

  private CheckListItemDto materialAcquisitionsAndGroupRestructuringPostInvestment;

  private CheckListItemDto auditedAnnualFinancialStatementsAndAuditorsReport;

  private CheckListItemDto newSubsidiariesCreated;

  private CheckListItemDto integrityDueDiligenceQuestionnaire;

  private CheckListItemDto riskAssessment;

  private CheckListItemDto harmfulTaxRegime;

  private CheckListItemDto kycFormForALegalEntity;

  private CheckListItemDto copyOfTheMemorandumOrArticlesOfAssociationOfTheCompany;

  private CheckListItemDto copyOfTheLatestAuditedReport;

  private CheckListItemDto theOwnershipStructureOfTheCompanySigned;

  private CheckListItemDto aChartThatDescribesTheLegalStructureOfTheProject;

  private CheckListItemDto certificateOfIncorporationOfEachLegalEntityHolding;

  private CheckListItemDto copyOfTheWrittenAuthorization;

  private CheckListItemDto theUltimateBeneficiaryOwners;

  private CheckListItemDto theLegalRepresentatives;

  private List<DocumentDto> documents = new ArrayList<DocumentDto>();

}
