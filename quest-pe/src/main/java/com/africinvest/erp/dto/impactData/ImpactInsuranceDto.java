package com.africinvest.erp.dto.impactData;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ImpactInsuranceDto extends ImpactDataDto {

  private Double breakdownPublic;

  private Double breakdownBanks;

  private Double breakdownInsurance;

  private Double breakdownCommunication;

  private Double breakdownRealEstate;

  private Double breakdownOtherPlacements;

  private Double claimsPaidLifeIndividuals;

  private boolean confirmationLetterFromAuditors;

  private Double claimsPaidLifeCollective;

  private Double claimsPaidNonLifeIndividuals;

  private Double claimsPaidNonLifeCorporates;

  private Double fullTimeWages;

  private Double fullTimeWagesForFemale;

  private Double grossPremiumsLifeIndividuals;

  private Double grossPremiumsLifeCorporates;

  private Double grossPremiumsNonLifeIndividuals;

  private Double grossPremiumsNonLifeCorporates;

  private Double grossPremiumsWomen;

  private Double grossPremiumsMen;

  private Double grossPremiumsRural;

  private Double grossPremiumsUrban;

  private Double incomeTaxes;

  private String listOfCertificationsAndEndorsements;

  private String listOfMembershipsAndPartnerships;

  private Integer numberOfInhouseBranches;

  private Integer numberOfBranchesOfBrokers;

  private Integer numberOfBranchesOutsideCapitalCity;

  private Integer numberOfFullTimeEmployees;

  private Integer numberOfTemporaryEmployees;

  private Integer numberOfFullTimeFemaleEmployees;

  private Integer numberOfTemporaryFemaleEmployees;

  private Integer numberOfJobsCreatedDuringYear;

  private Integer numberOfDepartures;

  private Integer numberOfEmployeesTrained;

  private Double otherTaxesPaidLocally;

  private Double percentage;

  private Double percentageOfClaimsReimbursed;

  private boolean signedAuditedAccounts;

  private Double trainingExpense;

  private Double totalGrossPremiums;

  private Double totalSalariesPaid;

}
