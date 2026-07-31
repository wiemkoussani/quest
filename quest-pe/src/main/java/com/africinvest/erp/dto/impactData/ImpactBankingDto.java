package com.africinvest.erp.dto.impactData;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ImpactBankingDto extends ImpactDataDto {

  private Double agriculturalActivities;

  private boolean confirmationLetterFromAuditors;

  private Double consumption;

  private Double fullTimeWages;

  private Double fullTimeWagesFemale;

  private Double industryAndManufacturing;

  private Double infrastructure;

  private Double incomeTaxes;

  private Double loanPortfolioWomen;

  private Double loansDisbursedDuringYear;

  private Double loanPortfolioMen;

  private String listOfCertificationsAndEndorsements;

  private String listOfMembershipsAndPartnerships;

  private Double netLoanportfolio;

  private Integer numberOfBranches;

  private Integer numberOfBranchesOutsideCapitalCity;

  private Integer numberOfFullTimeEmployees;

  private Integer numberOfTemporaryEmployees;

  private Integer numberOfFullTimeFemaleEmployees;

  private Integer numberOfTemporaryFemaleEmployees;

  private Integer numberOfEmployeesTrained;

  private Integer numberOfJobsCeatedDuringYear;

  private Integer numberOfDepartures;

  private Double otherTaxesPaidLocally;

  private Double percentageOfLoansDisbursedWithinTwelveDays;

  private Double percentage;

  private Double rural;

  private boolean signedAuditedAccounts;

  private Double services;

  private Double totalSalariesPaid;

  private Double totalHousingLoanPortfolio;

  private Double totalConsumerLoanPortfolio;

  private Double totalLoanPortfolio;

  private Double totalMicroentreprisesLoanPortfolio;

  private Double totalSmallEntreprisesLoanPortfolio;

  private Double totalMediumEntreprisesLoanPortfolio;

  private Double totalCorporateLoanPortfolio;

  private Double totalLoanPortfolioGovernments;

  private Double totalLoanPortfolioFinancialInsitutions;

  private Double trainingExpense;

  private Double urban;
}
