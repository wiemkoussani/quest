package com.africinvest.erp.domain.financial;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class ComprehensiveIncomeStatement extends FinancialStatement {

  @Column
  private Double otherNetChangesOfFinancialAssets;

  @Column
  private Double realizedGainLoss;

  @Column
  private Double transactionCost;

  @Column
  private Double interestIncome;

  @Column
  private Double dividendIncome;

  @Column
  private Double equalisationIncome;

  @Column
  private Double foreignExchangeDifference;

  @Column
  private Double totalNetIncome;

  @Column
  private Double investmentManagerFees;

  @Column
  private Double administrationFees;

  @Column
  private Double bankCharges;

  @Column
  private Double custodianFees;

  @Column
  private Double directorsFees;

  @Column
  private Double investmentCommitteeFees;

  @Column
  private Double professionalIndemnityFees;

  @Column
  private Double legalAndProfessionalFees;

  @Column
  private Double complianceAndRegulatoryFees;

  @Column
  private Double otherExpenses;

  @Column
  private Double totalOperatingExpenses;

  @Column
  private Double dividendDistribution;

  @Column
  private Double netMovementInNetAssets;

  public ComprehensiveIncomeStatement() {
  }
}
