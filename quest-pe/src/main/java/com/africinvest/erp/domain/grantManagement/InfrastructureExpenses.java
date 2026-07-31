package com.africinvest.erp.domain.grantManagement;

import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
@Getter
@Setter
public class InfrastructureExpenses {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private Double totalAmountOfInfrastructureWorks;

  private Double governmentCoverageOfInfrastructureExpenses;

  private Double percentage;

  private Double grantToBeAwarded;

  private Double maximumAmount;
}
