package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.domain.document.Document;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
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
public class DisbursementCheckList extends CheckList {

  /**** Previous Check List(s) ****/
  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem signingCheckList;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem indexOriginals;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem mostRecentSignedAnnualAuditCheckList;

  /*** Transaction Agreements ****/
  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem scannedCopiesOfSignedAgreementsMentioned;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem bankStampOnShareholderLoanAgreement;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem originalLetterFromBank;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem fundOfficerBankVerifyBankAccountDetailsPhone;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem originalLetterFromShareholder;

  /**** authorizations ****/
  // A. Investment includes a Share Issuance
  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem minutesOfExtraordinaryGeneralMeetingOfShareholders;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem minutesOfBoardOfDirectorsMeetings;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem specialReportOfAuditor;

  // B. Investment includes a Sale of Shares
  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem minutesOfBoardOfDirectorsMeetingShareholdersMeeting;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem documentShowingThatPreEmptiveRightClause;

  // C. Investment includes a Convertible Bond Issuance
  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem minutesOfBoardOfApprovingTheBondsPrefSharesIssue;

  /**** Compliance and KYC *****/
  // A. For the Company itself
  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem copyOfMemorandumOrArticlesOfAssociationOfCompany;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem organizationalChartOrLegalStructureOfCompanyPrinted;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem ownershipStructureOfCompanyPrintedOnItsLetterhead;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem listOfDirectorsAndSignatories;

  // B. For Shareholders who are Legal entities holding more than 10% of
  // shareholding
  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem copyOfMemorandumOrArticlesOfAssociationOfShareholder;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem organizationalChartOrLegalStructureOfShareholder;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem ownershipStructureOfShareholderPrintedOnItsLetterhead;

  // C. For Shareholders who are Natural Persons holding more than 10% of
  // shareholding
  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem originalCertifiedCopyOfCurrentValidPassport;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem applicableToSignatoriesLegalRepresentativesOfProjectCompany;

  // D. For Directors
  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem originalCertifiedCopyOfCurrentValidPassportForDicrector;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem proofOfAddressRecentUtilityBillOrBankStatement;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem applicableToSignatoriesLegalRepresentatives;

  /**** 4. CPs ****/
  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem cpAttachedAsScheduleOneHaveBeenAllClearedListOfCPs;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem listOfCPs;

  @Column
  private Date dropDeadDate;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem isDisbursementAmountEqualToAmountApprovedByIC;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem disbursementSheetPrintedFromInformationSystemProvingPortfolio;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem didYouEnterTheCompanyAndDealDetailsOnTheIntranet;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem hasThereBeenAnyMaterialAdverseEvent;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private CheckListItem checkThatSecondOrSubsequentRoundInvestmentAmountIsCovered;

  @OneToMany
  private List<Document> documents;

  public DisbursementCheckList() {
    this.documents = new ArrayList<Document>();
  }
}
