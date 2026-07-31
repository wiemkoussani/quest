package com.africinvest.erp.domain.financial;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class FinancialBanking extends Financial {

  @Column
  private Double averageLendingRate;

  @Column
  private Double averageCostOfFunding;

  @Column
  private Double averageOfOutstandingLoans;

  @Column
  private Double averageOfIndividualDepositAndSavingsAccounts;

  @Column
  private Double averageOfEmployees;

  @Column
  private Double averageOfBranchesAndOutlets;

  @Column
  private Double costToIncomeRatio;

  @Column
  private Double costOfRiskOrNetBankingIncome;

  @Column
  private Double costOfRisk;

  @Column
  private Double car;

  @Column
  private Double coverageRatio;

  @Column
  private Double depositsLoans;

  @Column
  private Double grossInterestIncome;

  @Column
  private Double grossInterestExpense;

  @Column
  private Double grossLoanPortfolio;

  @Column
  private Double grantsReceivedThroughHolding;

  @Column
  private Double grantsReceivedDirectlyByCompany;

  @Column
  private Double individualDepositsAndSavings;

  @Column
  private Double internationalLoansAndLines;

  @Column
  private Double lossLoanReserve;

  @Column
  private Double localInstitutionalDeposits;

  @Column
  private Double netInterestIncome;

  @Column
  private Double netBankingIncome;

  @Column
  private Double netLoanPortfolio;

  @Column
  private Double netEquity;

  @Column
  private Double offBalanceSheetGuarantees;

  @Column
  private Double operatingExpense;

  @Column
  private Double otherBankingIncome;

  @Column
  private Double profitAfterTaxes;

  @Column
  private Double parOrNonPerformingLoans;

  @Column
  private Double parOrNpl;

  @Column
  private Double returnOnAssets;

  @Column
  private Double returnOnEquity;

  @Column
  private Double totalAssets;

  @Column
  private Double totalCostOfTechnicalAssistance;

  @Column
  private Double technicalAssistanceCoverageByGrants;
}
