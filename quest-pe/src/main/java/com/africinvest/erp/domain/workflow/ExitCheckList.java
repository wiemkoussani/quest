package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.domain.document.Document;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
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
public class ExitCheckList extends CheckList {

  /**** 1. Previous Check List ****/
  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem signedAndClearedSigningCheckList;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem signedAndClearedDisbursementCheckList;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem signedPreviousAuditCheckList;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem indexOfFiledPaperOriginals;

  // I. Transaction Documents
  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem exitTermSheetLetterOfIntent;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem exitAgreement;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem letterOfResignationFromTheBoard;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem terminationLetterForShareholdersAgreement;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem externalLegalAndFinancialDDReport;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem legalOpinion;

  // II. Authorizations
  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem signedInvestmentCommitteeMinutesApprovingTheExit;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem signedMinutesOfBoardOfDirectorsOfFundApprovingTheExit;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem approvalOfTheAdvisoryCommitteeInCaseOfConflictOfInterest;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem approvalOfLegalDepartmentOnFinalWordVersions;

  /*** III. KYC ***/
  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem kycAndComplianceCheckListOnTheBuyerOfOurShares;

  // A. For Buyers who are Legal entities
  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem copyOfMemorandumOrArticlesOfAssociationOfBuyer;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem organizationalChartOrLegalStructureOfBuyer;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem ownershipStructureOfBuyerPrintedOnItsLetterhead;

  // B. For Buyers who are Natural Persons
  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem originalCertifiedCopyOfCurrentValidPassport;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem proofOfAddressRecentUtilityBillOrBankStatement;

  /**** IV. Conditions Precedent ****/
  @ElementCollection
  @CollectionTable
  private List<String> conditionsPrecedent;

  /**** V. Conditions Subsequent ****/
  @ElementCollection
  @CollectionTable
  private List<String> conditionsSubsequent;

  /**** VI. Earn out ***/
  @ElementCollection
  @CollectionTable
  private List<String> earnOut;

  @OneToMany
  private List<Document> documents;

  public ExitCheckList() {
    this.documents = new ArrayList<Document>();
  }
}
