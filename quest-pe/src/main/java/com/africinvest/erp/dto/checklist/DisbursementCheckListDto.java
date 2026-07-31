package com.africinvest.erp.dto.checklist;

import com.africinvest.erp.dto.document.DocumentDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DisbursementCheckListDto {

  private boolean alterable;

  private Long id;

  /**** Previous Check List(s) ****/

  private CheckListItemDto signingCheckList;

  private CheckListItemDto indexOriginals;

  private CheckListItemDto mostRecentSignedAnnualAuditCheckList;

  /*** Transaction Agreements ****/
  private CheckListItemDto scannedCopiesOfSignedAgreementsMentioned;

  private CheckListItemDto bankStampOnShareholderLoanAgreement;

  private CheckListItemDto originalLetterFromBank;

  private CheckListItemDto fundOfficerBankVerifyBankAccountDetailsPhone;

  private CheckListItemDto originalLetterFromShareholder;

  /**** authorizations ****/
  // A. Investment includes a Share Issuance

  private CheckListItemDto minutesOfExtraordinaryGeneralMeetingOfShareholders;

  private CheckListItemDto minutesOfBoardOfDirectorsMeetings;

  private CheckListItemDto specialReportOfAuditor;

  // B. Investment includes a Sale of Shares

  private CheckListItemDto minutesOfBoardOfDirectorsMeetingShareholdersMeeting;

  private CheckListItemDto documentShowingThatPreEmptiveRightClause;

  // C. Investment includes a Convertible Bond Issuance

  private CheckListItemDto minutesOfBoardOfApprovingTheBondsPrefSharesIssue;

  /**** Compliance and KYC *****/
  // A. For the Company itself

  private CheckListItemDto copyOfMemorandumOrArticlesOfAssociationOfCompany;

  private CheckListItemDto organizationalChartOrLegalStructureOfCompanyPrinted;

  private CheckListItemDto ownershipStructureOfCompanyPrintedOnItsLetterhead;

  private CheckListItemDto listOfDirectorsAndSignatories;

  // B. For Shareholders who are Legal entities holding more than 10% of
  // shareholding

  private CheckListItemDto copyOfMemorandumOrArticlesOfAssociationOfShareholder;

  private CheckListItemDto organizationalChartOrLegalStructureOfShareholder;

  private CheckListItemDto ownershipStructureOfShareholderPrintedOnItsLetterhead;

  // C. For Shareholders who are Natural Persons holding more than 10% of
  // shareholding

  private CheckListItemDto originalCertifiedCopyOfCurrentValidPassport;

  private CheckListItemDto applicableToSignatoriesLegalRepresentativesOfProjectCompany;

  // D. For Directors
  private CheckListItemDto originalCertifiedCopyOfCurrentValidPassportForDicrector;

  private CheckListItemDto proofOfAddressRecentUtilityBillOrBankStatement;

  private CheckListItemDto applicableToSignatoriesLegalRepresentatives;

  /**** 4. CPs ****/

  private CheckListItemDto cpAttachedAsScheduleOneHaveBeenAllClearedListOfCPs;

  private CheckListItemDto listOfCPs;

  private Long dropDeadDate;

  private CheckListItemDto isDisbursementAmountEqualToAmountApprovedByIC;

  private CheckListItemDto disbursementSheetPrintedFromInformationSystemProvingPortfolio;

  private CheckListItemDto didYouEnterTheCompanyAndDealDetailsOnTheIntranet;

  private CheckListItemDto hasThereBeenAnyMaterialAdverseEvent;

  private CheckListItemDto checkThatSecondOrSubsequentRoundInvestmentAmountIsCovered;

  private List<DocumentDto> documents = new ArrayList<DocumentDto>();
}
