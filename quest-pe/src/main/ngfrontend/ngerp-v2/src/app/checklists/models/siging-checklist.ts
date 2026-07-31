import { ChecklistItem } from './checklist-item';

export class SigingChecklist {
  alterable: boolean = false;
  id: number = null;

  /**** Checklist ****/
  complianceCheckList: ChecklistItem;

  /****** I - Due diligence documents *****/
  ddRequestList: ChecklistItem;
  certificateOfIncorporation: ChecklistItem;
  certificateOfNonBankruptcy: ChecklistItem;
  bylaws: ChecklistItem;
  shareholdersRegisterAndHistoryOfCapitalChanges: ChecklistItem;

  certificateOfGoodStanding: ChecklistItem;
  taxRegistration: ChecklistItem;
  certificateFromAPI: ChecklistItem;
  existingShareholdersAgreement: ChecklistItem;
  regulatoryLicenses: ChecklistItem;

  minutesOfTheConstitutiveFirstShareholdersMeeting: ChecklistItem;
  minutesOfOrdinaryGeneralMeetingsForTheLastTreeYears: ChecklistItem;
  minutesOfExtraordinaryGeneralMeetingsForTheLastTreeYears: ChecklistItem;
  boardMinutesForTheLastTreeYears: ChecklistItem;
  materialCommercialAgreements: ChecklistItem;

  materialFinancingAgreement: ChecklistItem;
  signedAuditorsReportsForTheLastTreeYears: ChecklistItem;
  externalLegalAndFinancialDDReport: ChecklistItem;

  /**** II - Transaction Documents *********/
  nda: ChecklistItem;
  termSheetLetterOfIntent: ChecklistItem;
  investmentAgreement: ChecklistItem;
  shareholdersAgreement: ChecklistItem;
  shareSubscriptionAgreement: ChecklistItem;

  shareholderLoanAgreement: ChecklistItem;
  sharePurchaseAgreement: ChecklistItem;
  assetsAndLiabilityGuaranteeIndemnityAgreement: ChecklistItem;
  putOptionAgreement: ChecklistItem;
  sharePledgeAgreement: ChecklistItem;

  proxiesAndPowerOfAttorneyForSigningParties: ChecklistItem;
  otherImportantAgreement: ChecklistItem;
  legalOpinionCoveringRepatriationOfProceedsOfTheInvestment: ChecklistItem;

  /****** III- Authorizations - Fund Documents ****/
  screeningMemo: ChecklistItem;
  investmentProposal: ChecklistItem;
  investmentCommitteeMinutesApprovingTheInvestment: ChecklistItem;
  investmentDecisionAndAuthorization: ChecklistItem;
  minutesOfTheBoardOfDirectorsOfTheFund: ChecklistItem;

  approvalOfTheAdvisoryCommitteeInCaseOfConflictOfInterest: ChecklistItem;
  emailOfApprovalOfLegalDepartmentOnfinalWordVersions: ChecklistItem;
  conformityWithTermSheetAndICApproval: ChecklistItem;

  /***** IV - Compliance  *****/
  integrityDueDiligenceQuestionnaire: ChecklistItem;
  riskAssessment: ChecklistItem;
  harmfulTaxRegime: ChecklistItem;

  /***** V - ESG  *****/
  eAndSQuestionnaireAndDDReport: ChecklistItem;
  corporateGovernanceQuestionnaire: ChecklistItem;
  cppQuestionnaire: ChecklistItem;
  esgDDReport: ChecklistItem;
  esgRequirementsAnnex: ChecklistItem;

  /***** VI - KYC Documents  *****/
  kycFormForALegalEntity: ChecklistItem;
  certificateOfIncorporationPostInvestment: ChecklistItem;
  copyOfTheMemorandumOrArticlesOfAssociationOfTheCompany: ChecklistItem;
  copyOfTheLatestAuditedReport: ChecklistItem;
  theOwnershipStructureOfTheCompanySigned: ChecklistItem;

  aChartThatDescribesTheLegalStructureOfTheProject: ChecklistItem;
  certificateOfIncorporationOfEachLegalEntityHolding: ChecklistItem;
  copyOfTheWrittenAuthorization: ChecklistItem;
  theUltimateBeneficiaryOwners: ChecklistItem;
  theLegalRepresentatives: ChecklistItem;

  /** */
  documents: any[];

  constructor() {
    /**** Checklist ****/
    this.complianceCheckList = new ChecklistItem();

    /****** I - Due diligence documents *****/
    this.ddRequestList = new ChecklistItem();
    this.certificateOfIncorporation = new ChecklistItem();
    this.certificateOfNonBankruptcy = new ChecklistItem();
    this.bylaws = new ChecklistItem();
    this.shareholdersRegisterAndHistoryOfCapitalChanges = new ChecklistItem();

    this.certificateOfGoodStanding = new ChecklistItem();
    this.taxRegistration = new ChecklistItem();
    this.certificateFromAPI = new ChecklistItem();
    this.existingShareholdersAgreement = new ChecklistItem();
    this.regulatoryLicenses = new ChecklistItem();

    this.minutesOfTheConstitutiveFirstShareholdersMeeting = new ChecklistItem();
    this.minutesOfOrdinaryGeneralMeetingsForTheLastTreeYears = new ChecklistItem();
    this.minutesOfExtraordinaryGeneralMeetingsForTheLastTreeYears = new ChecklistItem();
    this.boardMinutesForTheLastTreeYears = new ChecklistItem();
    this.materialCommercialAgreements = new ChecklistItem();

    this.materialFinancingAgreement = new ChecklistItem();
    this.signedAuditorsReportsForTheLastTreeYears = new ChecklistItem();
    this.externalLegalAndFinancialDDReport = new ChecklistItem();

    /**** II - Transaction Documents *********/
    this.nda = new ChecklistItem();
    this.termSheetLetterOfIntent = new ChecklistItem();
    this.investmentAgreement = new ChecklistItem();
    this.shareholdersAgreement = new ChecklistItem();
    this.shareSubscriptionAgreement = new ChecklistItem();

    this.shareholderLoanAgreement = new ChecklistItem();
    this.sharePurchaseAgreement = new ChecklistItem();
    this.assetsAndLiabilityGuaranteeIndemnityAgreement = new ChecklistItem();
    this.putOptionAgreement = new ChecklistItem();
    this.sharePledgeAgreement = new ChecklistItem();

    this.proxiesAndPowerOfAttorneyForSigningParties = new ChecklistItem();
    this.otherImportantAgreement = new ChecklistItem();
    this.legalOpinionCoveringRepatriationOfProceedsOfTheInvestment = new ChecklistItem();

    /****** III- Authorizations - Fund Documents ****/
    this.screeningMemo = new ChecklistItem();
    this.investmentProposal = new ChecklistItem();
    this.investmentCommitteeMinutesApprovingTheInvestment = new ChecklistItem();
    this.investmentDecisionAndAuthorization = new ChecklistItem();
    this.minutesOfTheBoardOfDirectorsOfTheFund = new ChecklistItem();

    this.approvalOfTheAdvisoryCommitteeInCaseOfConflictOfInterest = new ChecklistItem();
    this.emailOfApprovalOfLegalDepartmentOnfinalWordVersions = new ChecklistItem();
    this.conformityWithTermSheetAndICApproval = new ChecklistItem();

    /***** IV - Compliance  *****/
    this.integrityDueDiligenceQuestionnaire = new ChecklistItem();
    this.riskAssessment = new ChecklistItem();
    this.harmfulTaxRegime = new ChecklistItem();

    /***** V - ESG  *****/
    this.eAndSQuestionnaireAndDDReport = new ChecklistItem();
    this.corporateGovernanceQuestionnaire = new ChecklistItem();
    this.cppQuestionnaire = new ChecklistItem();
    this.esgDDReport = new ChecklistItem();
    this.esgRequirementsAnnex = new ChecklistItem();

    /***** VI - KYC Documents  *****/
    this.kycFormForALegalEntity = new ChecklistItem();
    this.certificateOfIncorporationPostInvestment = new ChecklistItem();
    this.copyOfTheMemorandumOrArticlesOfAssociationOfTheCompany = new ChecklistItem();
    this.copyOfTheLatestAuditedReport = new ChecklistItem();
    this.theOwnershipStructureOfTheCompanySigned = new ChecklistItem();

    this.aChartThatDescribesTheLegalStructureOfTheProject = new ChecklistItem();
    this.certificateOfIncorporationOfEachLegalEntityHolding = new ChecklistItem();
    this.copyOfTheWrittenAuthorization = new ChecklistItem();
    this.theUltimateBeneficiaryOwners = new ChecklistItem();
    this.theLegalRepresentatives = new ChecklistItem();

    /** */
    this.documents = [];
  }
}
