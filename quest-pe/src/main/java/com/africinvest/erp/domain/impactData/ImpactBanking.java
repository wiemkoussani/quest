package com.africinvest.erp.domain.impactData;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class ImpactBanking extends ImpactData {

  @Column
  private Double agriculturalActivities;

  @Column
  private boolean confirmationLetterFromAuditors;

  @Column
  private Double consumption;

  @Column
  private Double fullTimeWages;

  @Column
  private Double fullTimeWagesFemale;

  @Column
  private Double industryAndManufacturing;

  @Column
  private Double incomeTaxes;

  @Column
  private Double infrastructure;

  @Column
  private Double loansDisbursedDuringYear;

  @Column
  private Double loanPortfolioWomen;

  @Column
  private Double loanPortfolioMen;

  @Column
  private String listOfCertificationsAndEndorsements;

  @Column
  private String listOfMembershipsAndPartnerships;

  @Column
  private Double netLoanportfolio;

  @Column
  private Integer numberOfBranches;

  @Column
  private Integer numberOfBranchesOutsideCapitalCity;

  @Column
  private Integer numberOfFullTimeEmployees;

  @Column
  private Integer numberOfTemporaryEmployees;

  @Column
  private Integer numberOfFullTimeFemaleEmployees;

  @Column
  private Integer numberOfTemporaryFemaleEmployees;

  @Column
  private Integer numberOfJobsCeatedDuringYear;

  @Column
  private Integer numberOfEmployeesTrained;

  @Column
  private Integer numberOfDepartures;

  @Column
  private Double otherTaxesPaidLocally;

  @Column
  private Double percentageOfLoansDisbursedWithinTwelveDays;

  @Column
  private Double percentage;

  @Column
  private Double rural;

  @Column
  private boolean signedAuditedAccounts;

  @Column
  private Double services;

  @Column
  private Double totalSalariesPaid;

  @Column
  private Double totalLoanPortfolio;

  @Column
  private Double totalHousingLoanPortfolio;

  @Column
  private Double totalConsumerLoanPortfolio;

  @Column
  private Double totalMicroentreprisesLoanPortfolio;

  @Column
  private Double totalSmallEntreprisesLoanPortfolio;

  @Column
  private Double totalMediumEntreprisesLoanPortfolio;

  @Column
  private Double totalCorporateLoanPortfolio;

  @Column
  private Double totalLoanPortfolioGovernments;

  @Column
  private Double totalLoanPortfolioFinancialInsitutions;

  @Column
  private Double trainingExpense;

  @Column
  private Double urban;
}
