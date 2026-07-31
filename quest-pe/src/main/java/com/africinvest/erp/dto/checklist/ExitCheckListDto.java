package com.africinvest.erp.dto.checklist;

import com.africinvest.erp.dto.document.DocumentDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ExitCheckListDto {

  private boolean alterable;

  private Long id;

  /**** 1. Previous Check List ****/

  private CheckListItemDto signedAndClearedSigningCheckList;

  private CheckListItemDto signedAndClearedDisbursementCheckList;

  private CheckListItemDto signedPreviousAuditCheckList;

  private CheckListItemDto indexOfFiledPaperOriginals;

  // I. Transaction Documents

  private CheckListItemDto exitTermSheetLetterOfIntent;

  private CheckListItemDto exitAgreement;

  private CheckListItemDto letterOfResignationFromTheBoard;

  private CheckListItemDto terminationLetterForShareholdersAgreement;

  private CheckListItemDto externalLegalAndFinancialDDReport;

  private CheckListItemDto legalOpinion;

  // II. Authorizations
  private CheckListItemDto signedInvestmentCommitteeMinutesApprovingTheExit;

  private CheckListItemDto signedMinutesOfBoardOfDirectorsOfFundApprovingTheExit;

  private CheckListItemDto approvalOfTheAdvisoryCommitteeInCaseOfConflictOfInterest;

  private CheckListItemDto approvalOfLegalDepartmentOnFinalWordVersions;// <=====================================

  // approvalOfLegalDepartmentOnFinalWordVersionsOfTheExitAgreements;

  /*** III. KYC ***/
  private CheckListItemDto kycAndComplianceCheckListOnTheBuyerOfOurShares;

  // A. For Buyers who are Legal entities

  private CheckListItemDto copyOfMemorandumOrArticlesOfAssociationOfBuyer;

  private CheckListItemDto organizationalChartOrLegalStructureOfBuyer;// <=====================================

  // organizationalChartOrLegalStructureOfBuyerPrintedOnItsLetterhead;

  private CheckListItemDto ownershipStructureOfBuyerPrintedOnItsLetterhead;

  // B. For Buyers who are Natural Persons

  private CheckListItemDto originalCertifiedCopyOfCurrentValidPassport;

  private CheckListItemDto proofOfAddressRecentUtilityBillOrBankStatement;

  /**** IV. Conditions Precedent ****/
  private List<String> conditionsPrecedent;

  /**** V. Conditions Subsequent ****/
  private List<String> conditionsSubsequent;

  /**** VI. Earn out ***/
  private List<String> earnOut;

  private List<DocumentDto> documents = new ArrayList<DocumentDto>();

  public List<DocumentDto> getDocuments() {
    return documents;
  }
}
