package com.africinvest.erp.domain.position;

import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.fund.MultiCurrencyAmount;
import java.util.Date;
import java.util.List;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class Position {

  @Id
  private Long id;

  @OneToOne(fetch = FetchType.LAZY)
  @MapsId
  private FundCashflow fundCashflow;

  @Column
  private Date lastModification;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "softAmountCommitted_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "softAmountCommitted_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "softAmountCommitted_FC"))
  })
  private MultiCurrencyAmount softAmountCommitted;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "hardAmountCommitted_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "hardAmountCommitted_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "hardAmountCommitted_FC"))
  })
  private MultiCurrencyAmount hardAmountCommitted;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "amountCalled_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "amountCalled_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "amountCalled_FC"))
  })
  private MultiCurrencyAmount amountCalled;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "softCommittedUncalled_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "softCommittedUncalled_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "softCommittedUncalled_FC"))
  })
  private MultiCurrencyAmount softCommittedUncalled;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "hardCommittedUncalled_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "hardCommittedUncalled_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "hardCommittedUncalled_FC"))
  })
  private MultiCurrencyAmount hardCommittedUncalled;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "amountDisbursed_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "amountDisbursed_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "amountDisbursed_FC"))
  })
  private MultiCurrencyAmount amountDisbursed;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "amountCalledNotDisbursed_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "amountCalledNotDisbursed_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "amountCalledNotDisbursed_FC"))
  })
  private MultiCurrencyAmount amountCalledNotDisbursed;

  @Column(nullable = false)
  private Double quantityDisbursed = 0.0;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "hardCommittedNotDisbursed_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "hardCommittedNotDisbursed_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "hardCommittedNotDisbursed_FC"))
  })
  private MultiCurrencyAmount hardCommittedNotDisbursed;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "outstandingTotalValueOfSharesHeldAtCost_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "outstandingTotalValueOfSharesHeldAtCost_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "outstandingTotalValueOfSharesHeldAtCost_FC"))
  })
  private MultiCurrencyAmount outstandingTotalValueOfSharesHeldAtCost;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "totalValueOfSharesSubscribedVsTotalValueOfSharesPaid_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "totalValueOfSharesSubscribedVsTotalValueOfSharesPaid_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "totalValueOfSharesSubscribedVsTotalValueOfSharesPaid_FC"))
  })
  private MultiCurrencyAmount totalValueOfSharesSubscribedVsTotalValueOfSharesPaid;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "averageAcquisitionValuePerSharePaid_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "averageAcquisitionValuePerSharePaid_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "averageAcquisitionValuePerSharePaid_FC"))
  })
  private MultiCurrencyAmount averageAcquisitionValuePerSharePaid;

  @Embedded
  @AttributeOverrides({
          @AttributeOverride(name = "amountIC", column = @Column(name = "totalCapitalGainOrLossOnSharesExitedDue_IC")),
          @AttributeOverride(name = "amountCC", column = @Column(name = "totalCapitalGainOrLossOnSharesExitedDue_CC")),
          @AttributeOverride(name = "amountFC", column = @Column(name = "totalCapitalGainOrLossOnSharesExitedDue_FC"))
  })
  private MultiCurrencyAmount totalCapitalGainOrLossOnSharesExitedDue;

  @Embedded
  @AttributeOverrides({
          @AttributeOverride(name = "amountIC", column = @Column(name = "transactionFeeDueProceeds_IC")),
          @AttributeOverride(name = "amountCC", column = @Column(name = "transactionFeeDueProceeds_CC")),
          @AttributeOverride(name = "amountFC", column = @Column(name = "transactionFeeDueProceeds_FC"))
  })
  private MultiCurrencyAmount transactionFeeDueProceeds;
  @Embedded
  @AttributeOverrides({
          @AttributeOverride(name = "amountIC", column = @Column(name = "dividendsDueProceeds_IC")),
          @AttributeOverride(name = "amountCC", column = @Column(name = "dividendsDueProceeds_CC")),
          @AttributeOverride(name = "amountFC", column = @Column(name = "dividendsDueProceeds_FC"))
  })
  private MultiCurrencyAmount dividendsDueProceeds;
  @Embedded
  @AttributeOverrides({
          @AttributeOverride(name = "amountIC", column = @Column(name = "boardAllowanceFeeDue_IC")),
          @AttributeOverride(name = "amountCC", column = @Column(name = "boardAllowanceFeeDue_CC")),
          @AttributeOverride(name = "amountFC", column = @Column(name = "boardAllowanceFeeDue_FC"))
  })
  private MultiCurrencyAmount boardAllowanceFeeDue;
  @Embedded
  @AttributeOverrides({
          @AttributeOverride(name = "amountIC", column = @Column(name = "totalRevenuesDue_IC")),
          @AttributeOverride(name = "amountCC", column = @Column(name = "totalRevenuesDue_CC")),
          @AttributeOverride(name = "amountFC", column = @Column(name = "totalRevenuesDue_FC"))
  })
  private MultiCurrencyAmount totalRevenuesDue;
  @Embedded
  @AttributeOverrides({
          @AttributeOverride(name = "amountIC", column = @Column(name = "transactionFeeDueVsTransactionFeePerceived_IC")),
          @AttributeOverride(name = "amountCC", column = @Column(name = "transactionFeeDueVsTransactionFeePerceived_CC")),
          @AttributeOverride(name = "amountFC", column = @Column(name = "transactionFeeDueVsTransactionFeePerceived_FC"))
  })
  private MultiCurrencyAmount transactionFeeDueVsTransactionFeePerceived;
  @Embedded
  @AttributeOverrides({
          @AttributeOverride(name = "amountIC", column = @Column(name = "dividendsDueVsDividendsPerceived_IC")),
          @AttributeOverride(name = "amountCC", column = @Column(name = "dividendsDueVsDividendsPerceived_CC")),
          @AttributeOverride(name = "amountFC", column = @Column(name = "dividendsDueVsDividendsPerceived_FC"))
  })
  private MultiCurrencyAmount dividendsDueVsDividendsPerceived;
  @Embedded
  @AttributeOverrides({
          @AttributeOverride(name = "amountIC", column = @Column(name = "boardAllowanceFeeDueVsBoardAllowanceFeePerceived_IC")),
          @AttributeOverride(name = "amountCC", column = @Column(name = "boardAllowanceFeeDueVsBoardAllowanceFeePerceived_CC")),
          @AttributeOverride(name = "amountFC", column = @Column(name = "boardAllowanceFeeDueVsBoardAllowanceFeePerceived_FC"))
  })
  private MultiCurrencyAmount boardAllowanceFeeDueVsBoardAllowanceFeePerceived;
  @Embedded
  @AttributeOverrides({
          @AttributeOverride(name = "amountIC", column = @Column(name = "totalRevenuesDueVsTotalRevenuesPerceived_IC")),
          @AttributeOverride(name = "amountCC", column = @Column(name = "totalRevenuesDueVsTotalRevenuesPerceived_CC")),
          @AttributeOverride(name = "amountFC", column = @Column(name = "totalRevenuesDueVsTotalRevenuesPerceived_FC"))
  })
  private MultiCurrencyAmount totalRevenuesDueVsTotalRevenuesPerceived;
  @Embedded
  @AttributeOverrides({
          @AttributeOverride(name = "amountIC", column = @Column(name = "transactionFeePerceived_IC")),
          @AttributeOverride(name = "amountCC", column = @Column(name = "transactionFeePerceived_CC")),
          @AttributeOverride(name = "amountFC", column = @Column(name = "transactionFeePerceived_FC"))
  })
  private MultiCurrencyAmount transactionFeePerceived;
  @Embedded
  @AttributeOverrides({
          @AttributeOverride(name = "amountIC", column = @Column(name = "dividendsPerceived_IC")),
          @AttributeOverride(name = "amountCC", column = @Column(name = "dividendsPerceived_CC")),
          @AttributeOverride(name = "amountFC", column = @Column(name = "dividendsPerceived_FC"))
  })
  private MultiCurrencyAmount dividendsPerceived;
  @Embedded
  @AttributeOverrides({
          @AttributeOverride(name = "amountIC", column = @Column(name = "boardAllowanceFeePerceived_IC")),
          @AttributeOverride(name = "amountCC", column = @Column(name = "boardAllowanceFeePerceived_CC")),
          @AttributeOverride(name = "amountFC", column = @Column(name = "boardAllowanceFeePerceived_FC"))
  })
  private MultiCurrencyAmount boardAllowanceFeePerceived;
  @Embedded
  @AttributeOverrides({
          @AttributeOverride(name = "amountIC", column = @Column(name = "totalRevenuesPerceived_IC")),
          @AttributeOverride(name = "amountCC", column = @Column(name = "totalRevenuesPerceived_CC")),
          @AttributeOverride(name = "amountFC", column = @Column(name = "totalRevenuesPerceived_FC"))
  })
  private MultiCurrencyAmount totalRevenuesPerceived;

  @Embedded
  @AttributeOverrides({
          @AttributeOverride(name = "amountIC", column = @Column(name = "totalCapitalGainOrLossOnSharesExitedReceived_IC")),
          @AttributeOverride(name = "amountCC", column = @Column(name = "totalCapitalGainOrLossOnSharesExitedReceived_CC")),
          @AttributeOverride(name = "amountFC", column = @Column(name = "totalCapitalGainOrLossOnSharesExitedReceived_FC"))
  })
  private MultiCurrencyAmount totalCapitalGainOrLossOnSharesExitedReceived;

  @Embedded
  @AttributeOverrides({
          @AttributeOverride(name = "amountIC", column = @Column(name = "totalCapitalGainOrLossOnSharesExitedDueVsReceived_IC")),
          @AttributeOverride(name = "amountCC", column = @Column(name = "totalCapitalGainOrLossOnSharesExitedDueVsReceived_CC")),
          @AttributeOverride(name = "amountFC", column = @Column(name = "totalCapitalGainOrLossOnSharesExitedDueVsReceived_FC"))
  })
  private MultiCurrencyAmount totalCapitalGainOrLossOnSharesExitedDueVsTotalCapitalGainOrLossOnSharesExitedReceived;

  @Embedded
  @AttributeOverrides({
          @AttributeOverride(name = "amountIC", column = @Column(name = "capitalGainOrLossOnSharesExitedCommittedTransaction_IC")),
          @AttributeOverride(name = "amountCC", column = @Column(name = "capitalGainOrLossOnSharesExitedCommittedTransaction_CC")),
          @AttributeOverride(name = "amountFC", column = @Column(name = "capitalGainOrLossOnSharesExitedCommittedTransaction_FC"))
  })
  private MultiCurrencyAmount totalCapitalGainOrLossOnSharesExitedCommittedTransactionMethod;

  @Embedded
  @AttributeOverrides({
          @AttributeOverride(name = "amountIC", column = @Column(name = "capitalGainOrLossOnSharesExitedCommittedWeighted_IC")),
          @AttributeOverride(name = "amountCC", column = @Column(name = "capitalGainOrLossOnSharesExitedCommittedWeighted_CC")),
          @AttributeOverride(name = "amountFC", column = @Column(name = "capitalGainOrLossOnSharesExitedCommittedWeighted_FC"))
  })
  private MultiCurrencyAmount totalCapitalGainOrLossOnSharesExitedCommittedWeightedCostMethod;

  @Column(nullable = false)
  private Double quantityOfSharesSubscribedVsQuantityOfSharesPaid = 0.0;
  @Column(nullable = false)
  private Double outstandingQuantityOfSharesHeld = 0.0;


  @Column(nullable = false)
  private Double totalAcquiredQuantity = 0.0;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "nominalAcquired_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "nominalAcquired_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "nominalAcquired_FC"))
  })
  private MultiCurrencyAmount nominalAcquired;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "totalAcquisitionFees_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "totalAcquisitionFees_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "totalAcquisitionFees_FC"))
  })
  private MultiCurrencyAmount totalAcquisitionFees;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "totalAmountPaid_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "totalAmountPaid_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "totalAmountPaid_FC"))
  })
  private MultiCurrencyAmount totalAmountPaid;

  @Column(nullable = false)
  private Double totalQuantitySold = 0.0;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "totalAmountSold_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "totalAmountSold_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "totalAmountSold_FC"))
  })
  private MultiCurrencyAmount totalAmountSold;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "totalTransferCosts_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "totalTransferCosts_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "totalTransferCosts_FC"))
  })
  private MultiCurrencyAmount totalTransferCosts;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "totalAmountCeded_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "totalAmountCeded_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "totalAmountCeded_FC"))
  })
  private MultiCurrencyAmount totalAmountCeded;

  @Column(nullable = false)
  private Double totalRemainingQuantity = 0.0;

  @Column(nullable = false)
  private Double remainingQuantityT1 = 0.0;

  @Column(nullable = false)
  private Double remainingQuantityT2 = 0.0;

  @Column(nullable = false)
  private Double remainingQuantityT3 = 0.0;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "nominalAmountCeded_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "nominalAmountCeded_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "nominalAmountCeded_FC"))
  })
  private MultiCurrencyAmount nominalAmountCeded;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "totalNominalRemaining_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "totalNominalRemaining_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "totalNominalRemaining_FC"))
  })
  private MultiCurrencyAmount totalNominalRemaining;

  @Column(nullable = false)
  private Double transactionFeeDue = 0.0;

  @Column(nullable = false)
  private Double dividendsDue = 0.0;

  @Column(nullable = false)
  private Double attendanceTokensDue = 0.0;

  @Column(nullable = false)
  private Double salePVDue = 0.0;

  @Column(nullable = false)
  private Double transactionFeeReceived = 0.0;

  @Column(nullable = false)
  private Double dividendsReceived = 0.0;

  @Column(nullable = false)
  private Double attendanceTokensReceived = 0.0;

  @Column(nullable = false)
  private Double salePVReceived = 0.0;

  @Column(nullable = false)
  private Double totalRevenuesRealized = 0.0;

  @Column(nullable = false)
  private Double transactionFeeReceivable = 0.0;

  @Column(nullable = false)
  private Double dividendsReceivable = 0.0;

  @Column(nullable = false)
  private Double attendanceTokensReceivable = 0.0;

  @Column(nullable = false)
  private Double salePVReceivable = 0.0;

  @Column(nullable = false)
  private Double totalRevenuesReceivable = 0.0;

  @Column(nullable = false)
  private Double cost = 0.0;

  @Column(nullable = false)
  private Double realizedGain = 0.0;

  @Column(nullable = false)
  private Double simpleInterest = 0.0;

  @Column(nullable = false)
  private Double investedAmount = 0.0;

  @Column(nullable = false)
  private Double totalQuantityHeld = 0.0;

  @Column(nullable = false)
  private Double totalQuantityCommitted = 0.0;

  @Column(nullable = false)
  private Double capitalizedInterest = 0.0;

  @Column(nullable = false)
  private Double engagement = 0.0;

  @Column(nullable = false)
  private Double offBalanceCommitment = 0.0;

  @Column(nullable = false)
  private Double fees = 0.0;

  @Column(nullable = false)
  private Double cash = 0.0;

  @Column(nullable = false)
  private Double subscriptionPremium = 0.0;

  @Column(nullable = false)
  private Double valuation = 0.0;

  @Column(nullable = false)
  private Double unrealizedGain = 0.0;

  @Column(nullable = false)
  private Double callInvestmentDifference = 0.0;

  @Column(nullable = false)
  private Double signedAmount = 0.0;

  @Column(nullable = false)
  private Double residualCommitmentAmount = 0.0;

  @Column(nullable = false)
  private Double principalInvoiced = 0.0;

  @Column(nullable = false)
  private Double principalPaid = 0.0;

  @Column(nullable = false)
  private Double principalDue = 0.0;

  @Column(nullable = false)
  private Double netInterestsInvoiced = 0.0;

  @Column(nullable = false)
  private Double netInterestsPaid = 0.0;

  @Column(nullable = false)
  private Double netInterestsDue = 0.0;

  @Column(nullable = false)
  private Double transactionFeesInvoiced = 0.0;

  @Column(nullable = false)
  private Double transactionFeesPaid = 0.0;

  @Column(nullable = false)
  private Double transactionFeesDue = 0.0;

  @Column(nullable = false)
  private Double totalAmountDue = 0.0;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "totalNominalValueOfSharesPaid_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "totalNominalValueOfSharesPaid_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "totalNominalValueOfSharesPaid_FC"))
  })
  private MultiCurrencyAmount totalNominalValueOfSharesPaid;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "totalPremiumValueOfSharesPaid_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "totalPremiumValueOfSharesPaid_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "totalPremiumValueOfSharesPaid_FC"))
  })
  private MultiCurrencyAmount totalPremiumValueOfSharesPaid;


  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "totalValueOfSharesExitedCommitted_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "totalValueOfSharesExitedCommitted_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "totalValueOfSharesExitedCommitted_FC"))
  })
  private MultiCurrencyAmount totalValueOfSharesExitedCommitted;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "totalValueOfSharesExitedPerceived_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "totalValueOfSharesExitedPerceived_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "totalValueOfSharesExitedPerceived_FC"))
  })
  private MultiCurrencyAmount totalValueOfSharesExitedPerceived;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "totalNominalValueOfSharesExitedPerceived_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "totalNominalValueOfSharesExitedPerceived_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "totalNominalValueOfSharesExitedPerceived_FC"))
  })
  private MultiCurrencyAmount totalNominalValueOfSharesExitedPerceived;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "totalPremiumValueOfSharesExitedPerceived_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "totalPremiumValueOfSharesExitedPerceived_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "totalPremiumValueOfSharesExitedPerceived_FC"))
  })
  private MultiCurrencyAmount totalPremiumValueOfSharesExitedPerceived;


  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "totalCapitalGainOrLossBasedOnTheTransactionBasedMethod_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "totalCapitalGainOrLossBasedOnTheTransactionBasedMethod_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "totalCapitalGainOrLossBasedOnTheTransactionBasedMethod_FC"))
  })
  private MultiCurrencyAmount totalCapitalGainOrLossBasedOnTheTransactionBasedMethod;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "totalCapitalGainOrLossBasedOnTheWeightedAverageCostMethod_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "totalCapitalGainOrLossBasedOnTheWeightedAverageCostMethod_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "totalCapitalGainOrLossBasedOnTheWeightedAverageCostMethod_FC"))
  })
  private MultiCurrencyAmount totalCapitalGainOrLossBasedOnTheWeightedAverageCostMethod;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "outstandingTotalValueOfSharesSubscribed_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "outstandingTotalValueOfSharesSubscribed_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "outstandingTotalValueOfSharesSubscribed_FC"))
  })
  private MultiCurrencyAmount outstandingTotalValueOfSharesSubscribed;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "outstandingAmountCalled_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "outstandingAmountCalled_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "outstandingAmountCalled_FC"))
  })
  private MultiCurrencyAmount outstandingAmountCalled;

  @Column(nullable = false)
  private Double quantityOfSharesExitedCommitted = 0.0;

  @Column(nullable = false)
  private Double quantityOfSharesExitedCommittedVsQuantityOfSharesExitedPerceived = 0.0;

  @Column(nullable = false)
  private Double quantityOfSharesExitedPerceived = 0.0;

  @Column(nullable = false)
  private Double outstandingQuantityOfSharesSubscribed = 0.0;


  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
  @JoinColumn(name = "position_id")
  private List<PositionFieldValues> positionFieldValues;

}
