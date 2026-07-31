package com.africinvest.erp.agentic.model.portfolio;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@Getter
@Setter
@AllArgsConstructor
public class PortfolioPositionSlimDto {
    
    // Commitment Metrics
    private Double softAmountCommitted;
    private Double hardAmountCommitted;
    private Double amountCalled;
    private Double softCommittedVsAmountCalled;
    private Double hardCommittedVsAmountCalled;
    
    // Share Subscription & Payment Metrics
    private Double totalValueOfSharesSubscribed;
    private Double totalValueOfSharesPaid;
    private Double totalNominalValueOfSharesPaid;
    private Double totalPremiumValueOfSharesPaid;
    
    // Exited Shares - Committed Metrics
    private Double totalValueOfSharesExitedCommitted;
    private Double totalCapitalGainOrLossOnSharesExitedCommittedTransactionMethod;
    private Double totalCapitalGainOrLossOnSharesExitedCommittedWeightedCostMethod;
    
    // Exited Shares - Perceived Metrics
    private Double totalValueOfSharesExitedPerceived;
    private Double totalNominalValueOfSharesExitedPerceived;
    private Double totalPremiumValueOfSharesExitedPerceived;
    private Double totalCapitalGainOrLossOnSharesExitedPerceivedTransactionMethod;
    private Double totalCapitalGainOrLossOnSharesExitedPerceivedWeightedCostMethod;
    
    // Outstanding & Held Metrics
    private Double outstandingTotalValueOfSharesHeldAtCost;
    private Double totalValueOfSharesSubscribedVsTotalValueOfSharesPaid;
    private Double amountCalledVsTotalValueOfSharesPaid;
    private Double hardCommittedVsTotalValueOfSharesPaid;
    private Double outstandingTotalValueOfSharesSubscribed;
    private Double averageAcquisitionValuePerSharePaid;
    
    // Due Revenues Metrics
    private Double totalCapitalGainOrLossOnSharesExitedDue;
    private Double transactionFeeDue;
    private Double dividendsDue;
    private Double boardAllowanceFeeDue;
    private Double totalRevenuesDue;
    
    // Perceived Revenues Metrics
    private Double totalCapitalGainOrLossOnSharesExitedReceived;
    private Double transactionFeePerceived;
    private Double dividendsPerceived;
    private Double boardAllowanceFeePerceived;
    private Double totalRevenuesPerceived;
    
    // Due vs Perceived Comparisons
    private Double totalCapitalGainOrLossOnSharesExitedDueVsReceived;
    private Double transactionFeeDueVsTransactionFeePerceived;
    private Double dividendsDueVsDividendsPerceived;
    private Double boardAllowanceFeeDueVsBoardAllowanceFeePerceived;
    private Double totalRevenuesDueVsTotalRevenuesPerceived;
    
    // Quantity Metrics
    private Double quantityOfSharesSubscribed;
    private Double quantityOfSharesPaid;
    private Double quantityOfSharesExitedCommitted;
    private Double quantityOfSharesExitedPerceived;
    private Double quantityOfSharesExitedCommittedVsPerceived;
    private Double outstandingQuantityOfSharesHeld;
    private Double quantityOfSharesSubscribedVsQuantityOfSharesPaid;
    private Double outstandingQuantityOfSharesSubscribed;

  
}
