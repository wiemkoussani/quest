package com.africinvest.erp.domain.fund;

import com.africinvest.erp.domain.accessRights.OwnedEntityDealOrFundRelated;
import com.africinvest.erp.domain.committee.CommitteeMeeting;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.financialInstrument.InstrumentInfo;
import com.africinvest.erp.domain.loan.Loan;
import com.africinvest.erp.domain.loan.LoanPortion;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.InvestementCashflowType;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.Cashflow.CalculationMethodEnum;
import com.africinvest.erp.enumerations.CashflowInstrumentEnum;
import com.africinvest.erp.enumerations.CashflowTypeEnum;

import java.math.BigDecimal;
import java.util.*;
import jakarta.persistence.*;
import com.africinvest.erp.enumerations.CurrencyEnum;
import com.africinvest.erp.enumerations.InvestmentScopeEnum;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

import static com.africinvest.erp.service.impl.Fund.SubFundServiceImp.*;

@Audited
@Entity
@Getter
@Setter
public class FundCashflow implements OwnedEntityDealOrFundRelated {

  @Column
  private double averageCostPricePerShare;

  @Column
  private double amountInLcy;

  @Column
  private double amountInvestedInSPV;

  @Column
  private double amountInFcy;

  @Column
  private double balanceLoan;

  @ManyToOne(fetch = FetchType.LAZY)
  private Company company;

  @Column
  private Date creationDate;

  @Column
  private Date cessionDate;

  @Column(columnDefinition = "TEXT")
  private String description;

  @Column
  private Date date;

  @Column
  private double exchangeRate;

  @Column
  private double ebitdaMultiple;

  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter exitType;


  @ManyToOne
  private Fund fund;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;


  @ManyToOne
  private InvestementCashflowType transactionNature;

  @Column
  private Long numberOfShares;

  @Column
  private Long nominalValue;

  @Column
  private Long numberOfCB;

  @Column
  private double pricePerShare;

  @Column
  private double pricePerCB;

  @Column
  private double preMoneyValuation;

  @Column
  private double postMoneyValuation;

  @Column
  private double partialExitCashflow;

  @Column
  private double per;

  @Column
  private double priceToBook;

  @Column
  private double partCedeeEquity;

  @Column
  private double partNonCedeeEquity;

  @Column
  private double partCedeeDebt;

  @Column
  private double partNonCedeeDebt;

  @Column
  private double stockAction;


  @Column
  private double unrealizadCashflow;

  @Column
  private Double multipleSales;

  @Column
  private double realized;

  @ManyToOne
  private Parameter valuationMethod;

  @OneToMany(cascade = CascadeType.REMOVE, orphanRemoval = true)
  @JoinTable(
      name = "FundCashflow_Document",
      joinColumns = @JoinColumn(name = "FundCashflow_id"),
      inverseJoinColumns = @JoinColumn(name = "documents_id")
  )
  private List<Document> documents = new ArrayList<Document>();

  @ManyToOne
  private Currency currency;

  @Column
  private Integer yearOfReference;

  @NotAudited
  @ManyToOne
  private LoanPortion loanPortion;

  @ManyToOne
  private Loan loan;

  @ManyToOne
  private Parameter cashflowStage;

  @Column
  private double sharePremium;

  @ManyToOne
  private Parameter options;

  @ManyToOne
  private Deal deal;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "softAmountCommitted_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "softAmountCommitted_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "softAmountCommitted_FC"))
  })

  //dynamique
  private MultiCurrencyAmount softAmountCommitted;

  @Column
  private String capitalCallNumber;

  @Column
  private Date dueDateCapitalCall;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "amountCalled_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "amountCalled_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "amountCalled_FC"))
  })
  private MultiCurrencyAmount amountCalled;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "hardAmountCommitted_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "hardAmountCommitted_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "hardAmountCommitted_FC"))
  })
  private MultiCurrencyAmount hardAmountCommitted;

  @Column
  private Integer acquiredQuantity;

  @Column
  private Long unitPrice;

  @Column
  private Double issuancePremiumPerShare;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "totalValueOfShares_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "totalValueOfShares_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "totalValueOfShares_FC"))
  })
  private MultiCurrencyAmount totalValueOfShares;


  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "totalNominalAcquired_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "totalNominalAcquired_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "totalNominalAcquired_FC"))
  })
  private MultiCurrencyAmount totalNominalAcquired;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "totalAcquisitionFees_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "totalAcquisitionFees_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "totalAcquisitionFees_FC"))
  })
  private MultiCurrencyAmount totalAcquisitionFees;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "amountDisbursed_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "amountDisbursed_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "amountDisbursed_FC"))
  })
  private MultiCurrencyAmount amountDisbursed;

  @Column
  private Integer disbursedQuantity;

  @Column
  private Date valuationDate;

  @OneToMany(cascade = CascadeType.REMOVE, orphanRemoval = true)
  @JoinTable(
      name = "FundCashflow_Workings",
      joinColumns = @JoinColumn(name = "FundCashflow_id"),
      inverseJoinColumns = @JoinColumn(name = "workings_id")
  )
  private List<Document> workings = new ArrayList<Document>();

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "valuation_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "valuation_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "valuation_FC"))
  })
  private MultiCurrencyAmount valuation;

  @Column
  private Integer totalQuantitySold;

  @Column
  private Double unitPriceOfSale;

  @Column
  private Double unitTransferCosts;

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

  @Column
  private Date dateOfDisbursement;

  @Column
  private String invoiceNumber;

  @Column
  private Date invoiceDate;

  @Column
  private Date dueDate;

  // Principal

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "principalInvoiced_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "principalInvoiced_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "principalInvoiced_FC"))
  })
  private MultiCurrencyAmount principalInvoiced;

  @Column(columnDefinition = "boolean default false")
  private boolean isPrincipalPaid;

  @Column
  private Date principalPaymentDate;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "principalPaidAmount_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "principalPaidAmount_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "principalPaidAmount_FC"))
  })
  private MultiCurrencyAmount principalPaidAmount;

  // Net Interests
  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "netInterestsInvoiced_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "netInterestsInvoiced_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "netInterestsInvoiced_FC"))
  })
  private MultiCurrencyAmount netInterestsInvoiced;

  @Column(columnDefinition = "boolean default false")
  private boolean areInterestsPaid;

  @Column
  private Date interestPaymentDate;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "netInterestsPaidAmount_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "netInterestsPaidAmount_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "netInterestsPaidAmount_FC"))
  })
  private MultiCurrencyAmount netInterestsPaidAmount;

  //Transaction Fees

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "transactionFeesInvoiced_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "transactionFeesInvoiced_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "transactionFeesInvoiced_FC"))
  })
  private MultiCurrencyAmount transactionFeesInvoiced;

  @Column(columnDefinition = "boolean default false")
  private boolean areTransactionFeesPaid;

  @Column
  private Date transactionFeesPaymentDate;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "transactionFeesPaidAmount_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "transactionFeesPaidAmount_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "transactionFeesPaidAmount_FC"))
  })
  private MultiCurrencyAmount transactionFeesPaidAmount;

  // Fixed Interests

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "fixedInterestsInvoiced_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "fixedInterestsInvoiced_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "fixedInterestsInvoiced_FC"))
  })
  private MultiCurrencyAmount fixedInterestsInvoiced;

  @Column(columnDefinition = "boolean default false")
  private boolean areFixedInterestsPaid;

  @Column
  private Date fixedInterestsPaymentDate;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "fixedInterestsPaidAmount_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "fixedInterestsPaidAmount_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "fixedInterestsPaidAmount_FC"))
  })
  private MultiCurrencyAmount fixedInterestsPaidAmount;

  // Variable Interests

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "variableInterestsInvoiced_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "variableInterestsInvoiced_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "variableInterestsInvoiced_FC"))
  })
  private MultiCurrencyAmount variableInterestsInvoiced;

  @Column(columnDefinition = "boolean default false")
  private boolean areVariableInterestsPaid;

  @Column
  private Date variableInterestsPaymentDate;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "variableInterestsPaidAmount_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "variableInterestsPaidAmount_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "variableInterestsPaidAmount_FC"))
  })
  private MultiCurrencyAmount variableInterestsPaidAmount;

  // Late Interests Invoiced

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "lateInterestsInvoiced_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "lateInterestsInvoiced_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "lateInterestsInvoiced_FC"))
  })
  private MultiCurrencyAmount lateInterestsInvoiced;

  @Column(columnDefinition = "boolean default false")
  private boolean areLateInterestsPaid;

  @Column
  private Date lateInterestsPaymentDate;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "lateInterestsPaidAmount_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "lateInterestsPaidAmount_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "lateInterestsPaidAmount_FC"))
  })
  private MultiCurrencyAmount lateInterestsPaidAmount;

  // Withholding tax to deduct

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "withholdingTaxToDeductInvoiced_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "withholdingTaxToDeductInvoiced_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "withholdingTaxToDeductInvoiced_FC"))
  })
  private MultiCurrencyAmount withholdingTaxToDeductInvoiced;

  @Column(columnDefinition = "boolean default false")
  private boolean areWithholdingTaxToDeductPaid;

  @Column
  private Date withholdingTaxToDeductPaymentDate;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "withholdingTaxToDeductPaidAmount_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "withholdingTaxToDeductPaidAmount_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "withholdingTaxToDeductPaidAmount_FC"))
  })
  private MultiCurrencyAmount withholdingTaxToDeductPaidAmount;

  @ManyToOne
  private InstrumentInfo instrument;

  @Column(columnDefinition = "boolean default true")
  private boolean enableAutoConversion;

  @Column
  private Double totalValuePerShare;

  @Column

  private String shareNumber;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private CalculationMethodEnum calculationMethod;

  @Column
  private Integer quantityOfSharesExitedCommitted;

  @Column
  private Integer quantityOfSharesExitedPerceived;

  @Column
  private Double totalValuePerShareExited;

  @Column
  private Double totalValuePerShareExitCommitted;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "totalValueOfSharesExitedCommitted_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "totalValueOfSharesExitedCommitted_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "totalValueOfSharesExitedCommitted_FC"))
  })
  private MultiCurrencyAmount totalValueOfSharesExitedCommitted;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "totalValueOfSharesExitedPerceivedAtTotalValuePerShare_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "totalValueOfSharesExitedPerceivedAtTotalValuePerShare_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "totalValueOfSharesExitedPerceivedAtTotalValuePerShare_FC"))
  })
  private MultiCurrencyAmount totalValueOfSharesExitedPerceivedAtTotalValuePerShare;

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
      @AttributeOverride(name = "amountIC", column = @Column(name = "totalCapitalGainOrLossWeighted_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "totalCapitalGainOrLossWeighted_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "totalCapitalGainOrLossWeighted_FC"))
  })
  private MultiCurrencyAmount totalCapitalGainOrLossBasedOnTheWeightedAverageCostMethod;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "totalCapitalGainOrLossTransaction_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "totalCapitalGainOrLossTransaction_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "totalCapitalGainOrLossTransaction_FC"))
  })
  private MultiCurrencyAmount totalCapitalGainOrLossBasedOnTheTransactionBasedMethod;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "totalCapitalGainOrLossOnSharesExitedDue_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "totalCapitalGainOrLossOnSharesExitedDue_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "totalCapitalGainOrLossOnSharesExitedDue_FC"))
  })
  private MultiCurrencyAmount totalCapitalGainOrLossOnSharesExitedDue;
  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "transactionFeeDue_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "transactionFeeDue_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "transactionFeeDue_FC"))
  })
  private MultiCurrencyAmount transactionFeeDue;
  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "dividendsDue_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "dividendsDue_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "dividendsDue_FC"))
  })
  private MultiCurrencyAmount dividendsDue;
  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "boardAllowanceFeeDue_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "boardAllowanceFeeDue_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "boardAllowanceFeeDue_FC"))
  })
  private MultiCurrencyAmount boardAllowanceFeeDue;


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
      @AttributeOverride(name = "amountIC", column = @Column(name = "totalCapitalGainOrLossOnSharesExitedReceived_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "totalCapitalGainOrLossOnSharesExitedReceived_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "totalCapitalGainOrLossOnSharesExitedReceived_FC"))
  })
  private MultiCurrencyAmount totalCapitalGainOrLossOnSharesExitedReceived;


  private Double averageAcquisitionValuePerSharePaid;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "totalCapitalGainOrLossOnSharesExitedCommittedTransaction_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "totalCapitalGainOrLossOnSharesExitedCommittedTransaction_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "totalCapitalGainOrLossOnSharesExitedCommittedTransaction_FC"))
  })
  private MultiCurrencyAmount totalCapitalGainOrLossOnSharesExitedCommittedTransactionMethod;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "amountIC", column = @Column(name = "totalCapitalGainOrLossOnSharesExitedCommittedWeighted_IC")),
      @AttributeOverride(name = "amountCC", column = @Column(name = "totalCapitalGainOrLossOnSharesExitedCommittedWeighted_CC")),
      @AttributeOverride(name = "amountFC", column = @Column(name = "totalCapitalGainOrLossOnSharesExitedCommittedWeighted_FC"))
  })
  private MultiCurrencyAmount totalCapitalGainOrLossOnSharesExitedCommittedWeightedAverageCostMethod;

  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
  @BatchSize(size = 50)
  @JoinColumn(name = "cashflow_id")
  private List<CashflowFieldValues> cashflowFieldValues = new ArrayList<>();

  @ManyToOne
  private SubFund subFund;

  @ManyToOne
  private CommitteeMeeting committeeMeeting;

  private InvestmentScopeEnum investmentScope;

  private Double forexRateICToFC ;

  private Double forexRateICToCC ;







  public FundCashflow() {
    this.numberOfShares = 0L;
  }

  public double getSignedAmountInLcy() {
    return this.getAmountInLcy() * this.getTransactionNature().getSign();
  }

  public double getSignedAmountInFcy() {
    return this.getAmountInFcy() * this.getTransactionNature().getSign();
  }

  public double getAmountInFcy() {

    if(this.getTransactionNature()!=null &&
            this.getTransactionNature().getAmountInFcyEquivalent()!=null &&
            !this.getTransactionNature().getAmountInFcyEquivalent().isEmpty() )
    {
        return this.getCashflowAmountFromFormula(this.getTransactionNature().getAmountInFcyEquivalent(),CurrencyEnum.FUND);
    }
    return amountInFcy;
  }

  public double getAmountInLcy()
  {
    if(this.getTransactionNature()!=null &&
            this.getTransactionNature().getAmountInFcyEquivalent()!=null &&
            !this.getTransactionNature().getAmountInFcyEquivalent().isEmpty() )
    {
      return this.getCashflowAmountFromFormula(this.getTransactionNature().getAmountInFcyEquivalent(),CurrencyEnum.COMPANY);
    }
    return amountInLcy;
  }

  public double getSignedRealizedAmountInFcy() {
    return this.getRealized() * this.getTransactionNature().getSign();
  }

  public Long getSignedNumberOfShares() {
    return this.getNumberOfShares() * this.getTransactionNature().getSign();
  }

  public boolean isDateBeforeOrEqualsTo(Date date) {
    return this.getDate().getTime() <= date.getTime();
  }

  public boolean isDateGreaterThan(Date date) {
    return this.getDate().getTime() > date.getTime();

  }

  public boolean isTypeEqualsTo(CashflowTypeEnum type) {
    return this.getTransactionNature().getType().equals(type);

  }

  public boolean isInstrumentEqualsTo(CashflowInstrumentEnum type) {
    return this.getTransactionNature().getInstrument().equals(type);
  }

  @Override
  public boolean equals(Object obj) {
    boolean eq = false;
    if (obj instanceof FundCashflow cf) {
      eq = this.id.equals(cf.getId());
    }
    return eq;
  }

  public double getSignedRealizedAmount(int LFcy, boolean useDivestedPartCoeff, float divestedPart) {
    double amount;
    if (LFcy == 0 && !useDivestedPartCoeff) {
      throw new UnsupportedOperationException();
    }
    if (LFcy == 1) {
      amount = this.getSignedAmountInFcy();
    } else {
      amount = this.getSignedAmountInLcy();
    }
    return useDivestedPartCoeff ? amount * divestedPart : getSignedRealizedAmount(LFcy);
  }

  public double getSignedUnrealizedAmount(int LFcy, boolean useNotDivestedPartCoeff, float notDivestedPart) {
    double amount;
    if (LFcy == 0 && !useNotDivestedPartCoeff) {
      throw new UnsupportedOperationException();
    }
    if (LFcy == 1) {
      amount = this.getSignedAmountInFcy();
    } else {
      amount = this.getSignedAmountInLcy();
    }
    return useNotDivestedPartCoeff ? amount * notDivestedPart : getSignedRealizedAmount(LFcy);
  }

  public double getSignedOverallAmount(int lfcy) {

      if (lfcy == 1) {

        return this.getSignedAmountInFcy();
      } else {
        return this.getSignedAmountInLcy();
      }


  }


  public double getSignedRealizedAmount(int LFcy) {
    if (LFcy == 0) {
      throw new UnsupportedOperationException();
    }
    return this.getSignedRealizedAmountInFcy();
  }

  public  double getCashflowAmountFromFormula( String formula, CurrencyEnum currency) {
    double cashflowAmount=0.0d;
    if(formula!=null && !formula.isEmpty() ) {

      List<String> variablesList=extractVariables(formula);
      Map<String, Double> variableValuesMap=getvariableValuesMapFromCashflow(this,variablesList,currency);
      cashflowAmount= evaluateFormula(formula,variableValuesMap);

    }
    return cashflowAmount;
  }

  @Override
  public Set<AfricinvestEntity> getOwnersSet() {
    Set<AfricinvestEntity> owners = new HashSet<>();
    if (fund != null && fund.getFundOwners() != null) {
      owners.addAll(fund.getFundOwners());
    }
    return owners;
  }

  @Override
  public List<Deal> getDeals() {
    List<Deal> deals = new ArrayList<>();
    if (deal != null) {
      deals.add(deal);
    }
    return deals;
  }

  @Override
  public List<Fund> getFunds() {
    List<Fund> funds = new ArrayList<>();
    if (fund != null) {
      funds.add(fund);
    }
    return funds;
  }
}
