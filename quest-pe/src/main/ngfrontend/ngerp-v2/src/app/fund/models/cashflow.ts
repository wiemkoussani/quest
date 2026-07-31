export class Cashflow {
  id: number;
  amountInFcy: number;
  amountInLcy: number;
  averageCostPricePerShare: number;
  balanceLoan: number;
  cessionDate: number;
  company: any;
  date: number;
  desciption: Text;
  documents: any[];
  ebitdaMultiple: number;
  exchangeRate: number;
  exitType: any;
  fund: any;
  nominalValue: number;
  numberOfCB: number;
  numberOfShares: number;
  partCedeeDebt: number;
  partCedeeEquity: number;
  partNonCedeeDebt: number;
  partNonCedeeEquity: number;
  partialExitCashflow: number;
  per: number;
  postMoneyValuation: number;
  preMoneyValuation: number;
  pricePerCB: number;
  pricePerShare: number;
  priceToBook: number;
  stockAction: number;
  temporary: boolean;
  transactionNature: any;
  unrealizadCashflow: number;
  valuationMethod: any;
  softAmountCommittedIc: number;
  capitalCallNumber: string;
  dueDateCapitalCall: Date;
  amountCalledIc: number;
  hardAmountCommittedIc: number;
  acquiredQuantity: number;
  unitPrice: number;
  issuancePremiumPerShare: number;
  totalValueOfSharesIc: number;
  totalNominalAcquiredIc: number;
  totalAcquisitionFeesIc: number;
  amountDisbursedIc: number;
  disbursedQuantity: number;
  valuationDate: Date;
  workings: Document[] = [];
  valuationIc: number;
  totalQuantitySold: number;
  unitPriceOfSale: number;
  unitTransferCosts: number;
  totalAmountSoldIc: number;
  totalTransferCostsIc: number;
  dateOfDisbursement: Date;
  invoiceNumber: string;
  invoiceDate: Date;
  dueDate: Date;

  // Principal

  principalInvoiced: number;

  isPrincipalPaid: boolean;

  principalPaymentDate: Date;

  principalPaidAmount: number;

  // Net Interests
  netInterestsInvoiced: number;

  areInterestsPaid: boolean;

  interestPaymentDate: Date;

  netInterestsPaidAmount: number;

  //Transaction Fees

  transactionFeesInvoiced: number;

  areTransactionFeesPaid: boolean;

  transactionFeesPaymentDate: Date;

  transactionFeesPaidAmount: number;

  // Fixed Interests

  fixedInterestsInvoiced: number;

  areFixedInterestsPaid: boolean;

  fixedInterestsPaymentDate: Date;

  fixedInterestsPaidAmount: number;

  // Variable Interests

  variableInterestsInvoiced: number;

  areVariableInterestsPaid: boolean;

  variableInterestsPaymentDate: Date;

  variableInterestsPaidAmount: number;

  // Late Interests Invoiced

  lateInterestsInvoiced: number;

  areLateInterestsPaid: boolean;

  lateInterestsPaymentDate: Date;

  lateInterestsPaidAmount: number;

  // Withholding tax to deduct

  withholdingTaxToDeductInvoiced: number;

  areWithholdingTaxToDeductPaid: boolean;

  withholdingTaxToDeductPaymentDate: Date;

  withholdingTaxToDeductPaidAmount: number;

  totalValuePerShare: number;

  shareNumber: string;

  calculationMethod: string;

  quantityOfSharesExitedCommitted: number;

  quantityOfSharesExitedPerceived: number;

  totalValuePerShareExited: number;

  totalValuePerShareExitCommitted: number;

  totalValueOfSharesExitedCommittedIc: number;

  totalValueOfSharesExitedPerceivedIc: number;

  totalNominalValueOfSharesExitedPerceivedIc: number;

  totalPremiumValueOfSharesExitedPerceivedIc: number;

  totalCapitalGainOrLossBasedOnTheTransactionBasedMethodIc: number;

  totalCapitalGainOrLossBasedOnTheWeightedAverageCostMethodIc: number;

  totalCapitalGainOrLossOnSharesExitedDueIc: number;

  transactionFeeDueIc: number;

  dividendsDueIc: number;

  boardAllowanceFeeDueIc: number;

  transactionFeePerceivedIc: number;

  dividendsPerceivedIc: number;

  boardAllowanceFeePerceivedIc: number;
  totalCapitalGainOrLossOnSharesExitedCommittedTransactionMethodIc: number;
  totalCapitalGainOrLossOnSharesExitedCommittedWeightedAverageCostMethodIc: number;
  averageAcquisitionValuePerSharePaid: number;
  totalCapitalGainOrLossOnSharesExitedReceivedIc: number;


  constructor() {
    this.amountInFcy = 0;
    this.amountInLcy = 0;
    this.averageCostPricePerShare = 0;
    this.balanceLoan = 0;
    this.documents = [];
    this.ebitdaMultiple = 0;
    this.exchangeRate = 0;
    this.nominalValue = 0;
    this.numberOfCB = 0;
    this.numberOfShares = 0;
    this.partCedeeDebt = 0;
    this.partCedeeEquity = 0;
    this.partNonCedeeDebt = 0;
    this.partNonCedeeEquity = 0;
    this.partialExitCashflow = 0;
    this.per = 0;
    this.postMoneyValuation = 0;
    this.preMoneyValuation = 0;
    this.pricePerCB = 0;
    this.pricePerShare = 0;
    this.priceToBook = 0;
    this.stockAction = 0;
    this.temporary = false;
    this.unrealizadCashflow = 0;
    this.principalInvoiced = 0;
    this.principalPaidAmount = 0;
    this.netInterestsInvoiced = 0;
    this.netInterestsPaidAmount = 0;
    this.transactionFeesInvoiced = 0;
    this.transactionFeesPaidAmount = 0;
    this.fixedInterestsInvoiced = 0;
    this.fixedInterestsPaidAmount = 0;
    this.variableInterestsInvoiced = 0;
    this.variableInterestsPaidAmount = 0;
    this.lateInterestsInvoiced = 0;
    this.lateInterestsPaidAmount = 0;
    this.withholdingTaxToDeductInvoiced = 0;
    this.withholdingTaxToDeductPaidAmount = 0;
    this.totalValuePerShare = 0;
    this.shareNumber = '';
    this.boardAllowanceFeePerceivedIc = 0;
    this.totalCapitalGainOrLossOnSharesExitedCommittedTransactionMethodIc = 0;
    this.totalCapitalGainOrLossOnSharesExitedCommittedWeightedAverageCostMethodIc = 0;
    this.averageAcquisitionValuePerSharePaid = 0;
    this.totalCapitalGainOrLossOnSharesExitedReceivedIc = 0;
  }

  public convertTo(cashflow: Cashflow) {
    this.id = cashflow.id;
    this.amountInFcy = cashflow.amountInFcy;
    this.amountInLcy = cashflow.amountInLcy;
    this.averageCostPricePerShare =
      cashflow.averageCostPricePerShare != undefined ? cashflow.averageCostPricePerShare : 0;
    this.balanceLoan = cashflow.balanceLoan != undefined ? cashflow.balanceLoan : 0;
    this.cessionDate = cashflow.cessionDate != undefined ? cashflow.cessionDate : 0;
    this.company = cashflow.company;
    this.date = cashflow.date != undefined ? cashflow.date : 0;
    this.desciption = cashflow.desciption;
    this.documents = cashflow.documents;
    this.ebitdaMultiple = cashflow.ebitdaMultiple != undefined ? cashflow.ebitdaMultiple : 0;
    this.exchangeRate = cashflow.exchangeRate != undefined ? cashflow.exchangeRate : 0;
    this.exitType = cashflow.exitType;
    this.fund = cashflow.fund;
    this.nominalValue = cashflow.nominalValue != undefined ? cashflow.nominalValue : 0;
    this.numberOfCB = cashflow.numberOfCB != undefined ? cashflow.numberOfCB : 0;
    this.numberOfShares = cashflow.numberOfShares != undefined ? cashflow.numberOfShares : 0;
    this.per = cashflow.per != undefined ? cashflow.per : 0;
    this.postMoneyValuation = cashflow.postMoneyValuation != undefined ? cashflow.postMoneyValuation : 0;
    this.preMoneyValuation = cashflow.preMoneyValuation != undefined ? cashflow.preMoneyValuation : 0;
    this.pricePerCB = cashflow.pricePerCB != undefined ? cashflow.pricePerCB : 0;
    this.pricePerShare = cashflow.pricePerShare != undefined ? cashflow.pricePerShare : 0;
    this.priceToBook = cashflow.priceToBook != undefined ? cashflow.priceToBook : 0;
    this.transactionNature = cashflow.transactionNature;
    this.valuationMethod = cashflow.valuationMethod;
  }
}
