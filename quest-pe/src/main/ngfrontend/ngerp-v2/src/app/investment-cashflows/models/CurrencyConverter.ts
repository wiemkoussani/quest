interface ConversionMapping {
  [key: string]: {
    company: string;
    fund: string;
  };
}
export type AmountField =
  | 'Valuation'
  | 'AmountCalled'
  | 'SoftAmountCommitted'
  | 'HardAmountCommitted'
  | 'TotalValueOfShares'
  | 'TotalNominalAcquired'
  | 'TotalAcquisitionFees'
  | 'AmountDisbursed'
  | 'TotalAmountSold'
  | 'TotalTransferCosts'
  | 'PrincipalInvoiced'
  | 'PrincipalPaid'
  | 'NetInterestsInvoiced'
  | 'NetInterestsPaid'
  | 'TransactionFeesInvoiced'
  | 'TransactionFeesPaid'
  | 'FixedInterestsInvoiced'
  | 'FixedInterestsPaid'
  | 'VariableInterestsInvoiced'
  | 'VariableInterestsPaid'
  | 'LateInterestsInvoiced'
  | 'LateInterestsPaid'
  | 'WithholdingTaxToDeductInvoiced'
  | 'WithholdingTaxToDeductPaid'
  | 'totalValueOfSharesExitedCommitted'
  | 'totalValueOfSharesExitedPerceived'
  | 'totalNominalValueOfSharesExitedPerceived'
  | 'totalPremiumValueOfSharesExitedPerceived'
  | 'totalCapitalGainOrLossBasedOnTheTransactionBasedMethod'
  | 'totalCapitalGainOrLossBasedOnTheWeightedAverageCostMethod'
  | 'totalCapitalGainOrLossOnSharesExitedDue'
  | 'transactionFeeDue'
  | 'dividendsDue'
  | 'boardAllowanceFeeDue'
  | 'transactionFeePerceived'
  | 'dividendsPerceived'
  | 'boardAllowanceFeePerceived'
  | 'totalCapitalGainOrLossOnSharesExitedCommittedTransactionMethod'
  | 'totalCapitalGainOrLossOnSharesExitedCommittedWeightedAverageCostMethod'
  | 'averageAcquisitionValuePerSharePaid'
  | 'totalCapitalGainOrLossOnSharesExitedReceived'
  | 'totalValueOfSharesExitedPerceivedAtTotalValuePerShare';

export class CurrencyConverter {
  public static readonly conversionMapping: ConversionMapping = {
    valuation: { company: 'cashflowData.valuation.amountCC', fund: 'cashflowData.valuation.amountFC' },
    amountCalled: { company: 'cashflowData.amountCalled.amountCC', fund: 'cashflowData.amountCalled.amountFC' },
    softAmountCommitted: {
      company: 'cashflowData.softAmountCommitted.amountCC',
      fund: 'cashflowData.softAmountCommitted.amountFC',
    },
    hardAmountCommitted: {
      company: 'cashflowData.hardAmountCommitted.amountCC',
      fund: 'cashflowData.hardAmountCommitted.amountFC',
    },
    totalValueOfShares: {
      company: 'cashflowData.totalValueOfShares.amountCC',
      fund: 'cashflowData.totalValueOfShares.amountFC',
    },

    totalNominalAcquired: {
      company: 'cashflowData.totalNominalAcquired.amountCC',
      fund: 'cashflowData.totalNominalAcquired.amountFC',
    },
    totalAcquisitionFees: {
      company: 'cashflowData.totalAcquisitionFees.amountCC',
      fund: 'cashflowData.totalAcquisitionFees.amountFC',
    },
    amountDisbursed: {
      company: 'cashflowData.amountDisbursed.amountCC',
      fund: 'cashflowData.amountDisbursed.amountFC',
    },
    totalAmountSold: {
      company: 'cashflowData.totalAmountSold.amountCC',
      fund: 'cashflowData.totalAmountSold.amountFC',
    },
    totalTransferCosts: {
      company: 'cashflowData.totalTransferCosts.amountCC',
      fund: 'cashflowData.totalTransferCosts.amountFC',
    },
    principalInvoiced: {
      company: 'cashflowData.principalInvoiced.amountCC',
      fund: 'cashflowData.principalInvoiced.amountFC',
    },
    principalPaidAmount: {
      company: 'cashflowData.principalPaidAmount.amountCC',
      fund: 'cashflowData.principalPaidAmount.amountFC',
    },
    netInterestsInvoiced: {
      company: 'cashflowData.netInterestsInvoiced.amountCC',
      fund: 'cashflowData.netInterestsInvoiced.amountFC',
    },
    netInterestsPaidAmount: {
      company: 'cashflowData.netInterestsPaidAmount.amountCC',
      fund: 'cashflowData.netInterestsPaidAmount.amountFC',
    },
    transactionFeesInvoiced: {
      company: 'cashflowData.transactionFeesInvoiced.amountCC',
      fund: 'cashflowData.transactionFeesInvoiced.amountFC',
    },
    transactionFeesPaidAmount: {
      company: 'cashflowData.transactionFeesPaidAmount.amountCC',
      fund: 'cashflowData.transactionFeesPaidAmount.amountFC',
    },
    fixedInterestsInvoiced: {
      company: 'cashflowData.fixedInterestsInvoiced.amountCC',
      fund: 'cashflowData.fixedInterestsInvoiced.amountFC',
    },
    fixedInterestsPaidAmount: {
      company: 'cashflowData.fixedInterestsPaidAmount.amountCC',
      fund: 'cashflowData.fixedInterestsPaidAmount.amountFC',
    },
    variableInterestsInvoiced: {
      company: 'cashflowData.variableInterestsInvoiced.amountCC',
      fund: 'cashflowData.variableInterestsInvoiced.amountFC',
    },
    variableInterestsPaidAmount: {
      company: 'cashflowData.variableInterestsPaidAmount.amountCC',
      fund: 'cashflowData.variableInterestsPaidAmount.amountFC',
    },
    lateInterestsInvoiced: {
      company: 'cashflowData.lateInterestsInvoiced.amountCC',
      fund: 'cashflowData.lateInterestsInvoiced.amountFC',
    },
    lateInterestsPaidAmount: {
      company: 'cashflowData.lateInterestsPaidAmount.amountCC',
      fund: 'cashflowData.lateInterestsPaidAmount.amountFC',
    },
    withholdingTaxToDeductInvoiced: {
      company: 'cashflowData.withholdingTaxToDeductInvoiced.amountCC',
      fund: 'cashflowData.withholdingTaxToDeductInvoiced.amountFC',
    },
    withholdingTaxToDeductPaidAmount: {
      company: 'cashflowData.withholdingTaxToDeductPaidAmount.amountCC',
      fund: 'cashflowData.withholdingTaxToDeductPaidAmount.amountFC',
    },
    totalValueOfSharesExitedCommitted: {
      company: 'cashflowData.totalValueOfSharesExitedCommitted.amountCC',
      fund: 'cashflowData.totalValueOfSharesExitedCommitted.amountFC',
    },
    totalValueOfSharesExitedPerceived: {
      company: 'cashflowData.totalValueOfSharesExitedPerceived.amountCC',
      fund: 'cashflowData.totalValueOfSharesExitedPerceived.amountFC',
    },

    totalNominalValueOfSharesExitedPerceived: {
      company: 'cashflowData.totalNominalValueOfSharesExitedPerceived.amountCC',
      fund: 'cashflowData.totalNominalValueOfSharesExitedPerceived.amountFC',
    },

    totalPremiumValueOfSharesExitedPerceived: {
      company: 'cashflowData.totalPremiumValueOfSharesExitedPerceived.amountCC',
      fund: 'cashflowData.totalPremiumValueOfSharesExitedPerceived.amountFC',
    },

    totalCapitalGainOrLossBasedOnTheTransactionBasedMethod: {
      company: 'cashflowData.totalCapitalGainOrLossBasedOnTheTransactionBasedMethod.amountCC',
      fund: 'cashflowData.totalCapitalGainOrLossBasedOnTheTransactionBasedMethod.amountFC',
    },
    totalCapitalGainOrLossBasedOnTheWeightedAverageCostMethod: {
      company: 'cashflowData.totalCapitalGainOrLossBasedOnTheWeightedAverageCostMethod.amountCC',
      fund: 'cashflowData.totalCapitalGainOrLossBasedOnTheWeightedAverageCostMethod.amountFC',
    },
    totalCapitalGainOrLossOnSharesExitedDue: {
      company: 'cashflowData.totalCapitalGainOrLossOnSharesExitedDue.amountCC',
      fund: 'cashflowData.totalCapitalGainOrLossOnSharesExitedDue.amountFC',
    },

    transactionFeeDue: {
      company: 'cashflowData.transactionFeeDue.amountCC',
      fund: 'cashflowData.transactionFeeDue.amountFC',
    },

    dividendsDue: {
      company: 'cashflowData.dividendsDue.amountCC',
      fund: 'cashflowData.dividendsDue.amountFC',
    },

    boardAllowanceFeeDue: {
      company: 'cashflowData.boardAllowanceFeeDue.amountCC',
      fund: 'cashflowData.boardAllowanceFeeDue.amountFC',
    },

    transactionFeePerceived: {
      company: 'cashflowData.transactionFeePerceived.amountCC',
      fund: 'cashflowData.transactionFeePerceived.amountFC',
    },

    dividendsPerceived: {
      company: 'cashflowData.dividendsPerceived.amountCC',
      fund: 'cashflowData.dividendsPerceived.amountFC',
    },

    boardAllowanceFeePerceived: {
      company: 'cashflowData.boardAllowanceFeePerceived.amountCC',
      fund: 'cashflowData.boardAllowanceFeePerceived.amountFC',
    },
    totalCapitalGainOrLossOnSharesExitedCommittedTransactionMethod: {
      company: 'cashflowData.totalCapitalGainOrLossOnSharesExitedCommittedTransactionMethod.amountCC',
      fund: 'cashflowData.totalCapitalGainOrLossOnSharesExitedCommittedTransactionMethod.amountFC',
    },
    totalCapitalGainOrLossOnSharesExitedCommittedWeightedAverageCostMethod: {
      company: 'cashflowData.totalCapitalGainOrLossOnSharesExitedCommittedWeightedAverageCostMethod.amountCC',
      fund: 'cashflowData.totalCapitalGainOrLossOnSharesExitedCommittedWeightedAverageCostMethod.amountFC',
    },
    averageAcquisitionValuePerSharePaid: {
      company: 'cashflowData.averageAcquisitionValuePerSharePaid.amountCC',
      fund: 'cashflowData.averageAcquisitionValuePerSharePaid.amountFC',
    },
    totalCapitalGainOrLossOnSharesExitedReceived: {
      company: 'cashflowData.totalCapitalGainOrLossOnSharesExitedReceived.amountCC',
      fund: 'cashflowData.totalCapitalGainOrLossOnSharesExitedReceived.amountFC',
    },
    totalValueOfSharesExitedPerceivedAtTotalValuePerShare: {
      company: 'cashflowData.totalValueOfSharesExitedPerceivedAtTotalValuePerShare.amountCC',
      fund: 'cashflowData.totalValueOfSharesExitedPerceivedAtTotalValuePerShare.amountFC',
    },
  };

  public static readonly AMOUNT_FIELDS: Record<AmountField, string> = {
    Valuation: 'valuation',
    AmountCalled: 'amountCalled',
    SoftAmountCommitted: 'softAmountCommitted',
    HardAmountCommitted: 'hardAmountCommitted',
    TotalValueOfShares: 'totalValueOfShares',
    TotalNominalAcquired: 'totalNominalAcquired',
    TotalAcquisitionFees: 'totalAcquisitionFees',
    AmountDisbursed: 'amountDisbursed',
    TotalAmountSold: 'totalAmountSold',
    TotalTransferCosts: 'totalTransferCosts',
    PrincipalInvoiced: 'principalInvoiced',
    PrincipalPaid: 'principalPaidAmount',
    NetInterestsInvoiced: 'netInterestsInvoiced',
    NetInterestsPaid: 'netInterestsPaidAmount',
    TransactionFeesInvoiced: 'transactionFeesInvoiced',
    TransactionFeesPaid: 'transactionFeesPaidAmount',
    FixedInterestsInvoiced: 'fixedInterestsInvoiced',
    FixedInterestsPaid: 'fixedInterestsPaidAmount',
    VariableInterestsInvoiced: 'variableInterestsInvoiced',
    VariableInterestsPaid: 'variableInterestsPaidAmount',
    LateInterestsInvoiced: 'lateInterestsInvoiced',
    LateInterestsPaid: 'lateInterestsPaidAmount',
    WithholdingTaxToDeductInvoiced: 'withholdingTaxToDeductInvoiced',
    WithholdingTaxToDeductPaid: 'withholdingTaxToDeductPaidAmount',
    totalValueOfSharesExitedCommitted: 'totalValueOfSharesExitedCommitted',
    totalValueOfSharesExitedPerceived: 'totalValueOfSharesExitedPerceived',
    totalNominalValueOfSharesExitedPerceived: 'totalNominalValueOfSharesExitedPerceived',
    totalPremiumValueOfSharesExitedPerceived: 'totalPremiumValueOfSharesExitedPerceived',
    totalCapitalGainOrLossBasedOnTheWeightedAverageCostMethod:
      'totalCapitalGainOrLossBasedOnTheWeightedAverageCostMethod',
    totalCapitalGainOrLossBasedOnTheTransactionBasedMethod: 'totalCapitalGainOrLossBasedOnTheTransactionBasedMethod',
    totalCapitalGainOrLossOnSharesExitedDue: 'totalCapitalGainOrLossOnSharesExitedDue',
    transactionFeeDue: 'transactionFeeDue',
    dividendsDue: 'dividendsDue',
    boardAllowanceFeeDue: 'boardAllowanceFeeDue',
    transactionFeePerceived: 'transactionFeePerceived',
    dividendsPerceived: 'dividendsPerceived',
    boardAllowanceFeePerceived: 'boardAllowanceFeePerceived',
    totalCapitalGainOrLossOnSharesExitedCommittedTransactionMethod:
      'totalCapitalGainOrLossOnSharesExitedCommittedTransactionMethod',
    totalCapitalGainOrLossOnSharesExitedCommittedWeightedAverageCostMethod:
      'totalCapitalGainOrLossOnSharesExitedCommittedWeightedAverageCostMethod',
    averageAcquisitionValuePerSharePaid: 'averageAcquisitionValuePerSharePaid',
    totalCapitalGainOrLossOnSharesExitedReceived: 'totalCapitalGainOrLossOnSharesExitedReceived',
    totalValueOfSharesExitedPerceivedAtTotalValuePerShare: 'totalValueOfSharesExitedPerceivedAtTotalValuePerShare',

  };
}
