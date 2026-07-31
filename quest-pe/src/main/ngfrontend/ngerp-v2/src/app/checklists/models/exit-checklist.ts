import { ChecklistItem } from './checklist-item';

export class ExitChecklist {
  alterable: boolean = false;
  id: number = null;

  /**** 1. Previous CheckList(s) ****/
  signedAndClearedSigningCheckList: ChecklistItem;
  signedAndClearedDisbursementCheckList: ChecklistItem;
  signedPreviousAuditCheckList: ChecklistItem;
  indexOfFiledPaperOriginals: ChecklistItem;

  /****** 2. Transaction Documents *****/
  exitTermSheetLetterOfIntent: ChecklistItem;
  exitAgreement: ChecklistItem;
  letterOfResignationFromTheBoard: ChecklistItem;
  terminationLetterForShareholdersAgreement: ChecklistItem;
  externalLegalAndFinancialDDReport: ChecklistItem;
  legalOpinion: ChecklistItem;

  /**** 3. Authorizationst *********/
  signedInvestmentCommitteeMinutesApprovingTheExit: ChecklistItem;
  signedMinutesOfBoardOfDirectorsOfFundApprovingTheExit: ChecklistItem;
  approvalOfTheAdvisoryCommitteeInCaseOfConflictOfInterest: ChecklistItem;
  approvalOfLegalDepartmentOnFinalWordVersions: ChecklistItem;

  /****** 4. KYC ****/
  kycAndComplianceCheckListOnTheBuyerOfOurShares: ChecklistItem;
  copyOfMemorandumOrArticlesOfAssociationOfBuyer: ChecklistItem;
  organizationalChartOrLegalStructureOfBuyer: ChecklistItem;
  ownershipStructureOfBuyerPrintedOnItsLetterhead: ChecklistItem;
  originalCertifiedCopyOfCurrentValidPassport: ChecklistItem;
  proofOfAddressRecentUtilityBillOrBankStatement: ChecklistItem;

  /***** 5. Conditions Precedent *****/
  conditionsPrecedent: string[];

  /***** 6. Conditions Subsequent *****/
  conditionsSubsequent: string[];

  /***** 5. Conditions Precedent *****/
  earnOut: string[];
  /*** */
  documents: any[];

  constructor() {
    /**** 1. Previous CheckList(s) ****/
    this.signedAndClearedSigningCheckList = new ChecklistItem();
    this.signedAndClearedDisbursementCheckList = new ChecklistItem();
    this.signedPreviousAuditCheckList = new ChecklistItem();
    this.indexOfFiledPaperOriginals = new ChecklistItem();

    /****** 2. Transaction Documents *****/
    this.exitTermSheetLetterOfIntent = new ChecklistItem();
    this.exitAgreement = new ChecklistItem();
    this.letterOfResignationFromTheBoard = new ChecklistItem();
    this.terminationLetterForShareholdersAgreement = new ChecklistItem();
    this.externalLegalAndFinancialDDReport = new ChecklistItem();
    this.legalOpinion = new ChecklistItem();

    /**** 3. Authorizationst *********/
    this.signedInvestmentCommitteeMinutesApprovingTheExit = new ChecklistItem();
    this.signedMinutesOfBoardOfDirectorsOfFundApprovingTheExit = new ChecklistItem();
    this.approvalOfTheAdvisoryCommitteeInCaseOfConflictOfInterest = new ChecklistItem();
    this.approvalOfLegalDepartmentOnFinalWordVersions = new ChecklistItem();

    /****** 4. KYC ****/
    this.kycAndComplianceCheckListOnTheBuyerOfOurShares = new ChecklistItem();
    this.copyOfMemorandumOrArticlesOfAssociationOfBuyer = new ChecklistItem();
    this.organizationalChartOrLegalStructureOfBuyer = new ChecklistItem();
    this.ownershipStructureOfBuyerPrintedOnItsLetterhead = new ChecklistItem();
    this.originalCertifiedCopyOfCurrentValidPassport = new ChecklistItem();
    this.proofOfAddressRecentUtilityBillOrBankStatement = new ChecklistItem();

    /***** 5. Conditions Precedent *****/
    this.conditionsPrecedent = [];

    /***** 6. Conditions Subsequent *****/
    this.conditionsSubsequent = [];

    /***** 5. Conditions Precedent *****/
    this.earnOut = [];
    /** */
    this.documents = [];
  }
}
