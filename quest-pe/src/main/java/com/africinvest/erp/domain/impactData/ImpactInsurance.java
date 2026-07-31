package com.africinvest.erp.domain.impactData;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class ImpactInsurance extends ImpactData {

  @Column
  private Double breakdownPublic;

  @Column
  private Double breakdownBanks;

  @Column
  private Double breakdownInsurance;

  @Column
  private Double breakdownCommunication;

  @Column
  private Double breakdownRealEstate;

  @Column
  private Double breakdownOtherPlacements;

  @Column
  private Double claimsPaidLifeIndividuals;

  @Column
  private boolean confirmationLetterFromAuditors;

  @Column
  private Double claimsPaidLifeCollective;

  @Column
  private Double claimsPaidNonLifeIndividuals;

  @Column
  private Double claimsPaidNonLifeCorporates;

  @Column
  private Double fullTimeWages;

  @Column
  private Double fullTimeWagesForFemale;

  @Column
  private Double grossPremiumsLifeIndividuals;

  @Column
  private Double grossPremiumsLifeCorporates;

  @Column
  private Double grossPremiumsNonLifeIndividuals;

  @Column
  private Double grossPremiumsNonLifeCorporates;

  @Column
  private Double grossPremiumsWomen;

  @Column
  private Double grossPremiumsMen;

  @Column
  private Double grossPremiumsRural;

  @Column
  private Double grossPremiumsUrban;

  @Column
  private Double incomeTaxes;

  @Column
  private String listOfCertificationsAndEndorsements;

  @Column
  private String listOfMembershipsAndPartnerships;

  @Column
  private Integer numberOfInhouseBranches;

  @Column
  private Integer numberOfBranchesOfBrokers;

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
  private Integer numberOfJobsCreatedDuringYear;

  @Column
  private Integer numberOfDepartures;

  @Column
  private Integer numberOfEmployeesTrained;

  @Column
  private Double otherTaxesPaidLocally;

  @Column
  private Double percentage;

  @Column
  private Double percentageOfClaimsReimbursed;

  @Column
  private boolean signedAuditedAccounts;

  @Column
  private Double totalSalariesPaid;

  @Column
  private Double trainingExpense;

  @Column
  private Double totalGrossPremiums;
}
