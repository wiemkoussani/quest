import { ChecklistItem } from './checklist-item';

export class DisbursementChecklist {
  alterable: boolean = false;
  id: number = null;

  /**** Previous checklist(s) ****/
  signingCheckList: ChecklistItem;
  indexOriginals: ChecklistItem;
  mostRecentSignedAnnualAuditCheckList: ChecklistItem;
  /****** Transaction Agreements *****/
  scannedCopiesOfSignedAgreementsMentioned: ChecklistItem;
  bankStampOnShareholderLoanAgreement: ChecklistItem;
  originalLetterFromBank: ChecklistItem;
  fundOfficerBankVerifyBankAccountDetailsPhone: ChecklistItem;
  originalLetterFromShareholder: ChecklistItem;

  /**** Authorizations *********/
  minutesOfExtraordinaryGeneralMeetingOfShareholders: ChecklistItem;
  minutesOfBoardOfDirectorsMeetings: ChecklistItem;
  specialReportOfAuditor: ChecklistItem;
  minutesOfBoardOfDirectorsMeetingShareholdersMeeting: ChecklistItem;
  documentShowingThatPreEmptiveRightClause: ChecklistItem;
  minutesOfBoardOfApprovingTheBondsPrefSharesIssue: ChecklistItem;

  /****** Compliance and KYC ****/
  copyOfMemorandumOrArticlesOfAssociationOfCompany: ChecklistItem;
  organizationalChartOrLegalStructureOfCompanyPrinted: ChecklistItem;
  ownershipStructureOfCompanyPrintedOnItsLetterhead: ChecklistItem;
  listOfDirectorsAndSignatories: ChecklistItem;

  copyOfMemorandumOrArticlesOfAssociationOfShareholder: ChecklistItem;
  organizationalChartOrLegalStructureOfShareholder: ChecklistItem;
  ownershipStructureOfShareholderPrintedOnItsLetterhead: ChecklistItem;

  originalCertifiedCopyOfCurrentValidPassport: ChecklistItem;
  applicableToSignatoriesLegalRepresentativesOfProjectCompany: ChecklistItem;

  originalCertifiedCopyOfCurrentValidPassportForDicrector: ChecklistItem;
  proofOfAddressRecentUtilityBillOrBankStatement: ChecklistItem;
  applicableToSignatoriesLegalRepresentatives: ChecklistItem;

  /***** CPs *****/
  cpAttachedAsScheduleOneHaveBeenAllClearedListOfCPs: ChecklistItem;
  listOfCPs: ChecklistItem;
  dropDeadDate: Date;
  isDisbursementAmountEqualToAmountApprovedByIC: ChecklistItem;
  disbursementSheetPrintedFromInformationSystemProvingPortfolio: ChecklistItem;
  hasThereBeenAnyMaterialAdverseEvent: ChecklistItem;
  checkThatSecondOrSubsequentRoundInvestmentAmountIsCovered: ChecklistItem;
  /** */
  documents: any[];

  constructor() {
    /**** Previous checklist(s) ****/
    this.signingCheckList = new ChecklistItem();
    this.indexOriginals = new ChecklistItem();
    this.mostRecentSignedAnnualAuditCheckList = new ChecklistItem();

    /****** Transaction Agreements *****/
    this.scannedCopiesOfSignedAgreementsMentioned = new ChecklistItem();
    this.bankStampOnShareholderLoanAgreement = new ChecklistItem();
    this.originalLetterFromBank = new ChecklistItem();
    this.fundOfficerBankVerifyBankAccountDetailsPhone = new ChecklistItem();
    this.originalLetterFromShareholder = new ChecklistItem();

    /**** Authorizations *********/
    this.minutesOfExtraordinaryGeneralMeetingOfShareholders = new ChecklistItem();
    this.minutesOfBoardOfDirectorsMeetings = new ChecklistItem();
    this.specialReportOfAuditor = new ChecklistItem();

    this.minutesOfBoardOfDirectorsMeetingShareholdersMeeting = new ChecklistItem();
    this.documentShowingThatPreEmptiveRightClause = new ChecklistItem();

    this.minutesOfBoardOfApprovingTheBondsPrefSharesIssue = new ChecklistItem();

    /****** Compliance and KYC ****/
    this.copyOfMemorandumOrArticlesOfAssociationOfCompany = new ChecklistItem();
    this.organizationalChartOrLegalStructureOfCompanyPrinted = new ChecklistItem();
    this.ownershipStructureOfCompanyPrintedOnItsLetterhead = new ChecklistItem();
    this.listOfDirectorsAndSignatories = new ChecklistItem();

    this.copyOfMemorandumOrArticlesOfAssociationOfShareholder = new ChecklistItem();
    this.organizationalChartOrLegalStructureOfShareholder = new ChecklistItem();
    this.ownershipStructureOfShareholderPrintedOnItsLetterhead = new ChecklistItem();

    this.originalCertifiedCopyOfCurrentValidPassport = new ChecklistItem();
    this.applicableToSignatoriesLegalRepresentativesOfProjectCompany = new ChecklistItem();

    this.originalCertifiedCopyOfCurrentValidPassportForDicrector = new ChecklistItem();
    this.proofOfAddressRecentUtilityBillOrBankStatement = new ChecklistItem();
    this.applicableToSignatoriesLegalRepresentatives = new ChecklistItem();

    /***** CPs *****/
    this.cpAttachedAsScheduleOneHaveBeenAllClearedListOfCPs = new ChecklistItem();
    this.listOfCPs = new ChecklistItem();
    this.dropDeadDate = null;
    this.isDisbursementAmountEqualToAmountApprovedByIC = new ChecklistItem();
    this.disbursementSheetPrintedFromInformationSystemProvingPortfolio = new ChecklistItem();
    this.hasThereBeenAnyMaterialAdverseEvent = new ChecklistItem();
    this.checkThatSecondOrSubsequentRoundInvestmentAmountIsCovered = new ChecklistItem();

    /** */
    this.documents = [];
  }
}
