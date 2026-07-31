package com.africinvest.erp.domain.grantManagement;

import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

@Entity
@Getter
@Setter
public class FinancialPlan {


  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Embedded
  @AttributeOverride(name = "amount", column = @Column(name = "socialCapital_amount"))
  @AttributeOverride(name = "percentage", column = @Column(name = "socialCapital_percentage"))
  private DecisionFinancialPlan socialCapital;

  @Embedded
  @AttributeOverride(name = "amount", column = @Column(name = "equityCapital_amount"))
  @AttributeOverride(name = "percentage", column = @Column(name = "equityCapital_percentage"))
  private DecisionFinancialPlan equityCapital;

  @Embedded
  @AttributeOverride(name = "amount", column = @Column(name = "associatedCurrentAccounts_amount"))
  @AttributeOverride(name = "percentage", column = @Column(name = "associatedCurrentAccounts_percentage"))
  private DecisionFinancialPlan associatedCurrentAccounts;

  @Embedded
  @AttributeOverride(name = "amount", column = @Column(name = "termCredit_amount"))
  @AttributeOverride(name = "percentage", column = @Column(name = "termCredit_percentage"))
  private DecisionFinancialPlan termCredit;

  @Embedded
  @AttributeOverride(name = "amount", column = @Column(name = "shortTermCredit_amount"))
  @AttributeOverride(name = "percentage", column = @Column(name = "shortTermCredit_percentage"))
  private DecisionFinancialPlan shortTermCredit;

  @Embedded
  @AttributeOverride(name = "amount", column = @Column(name = "mediumTermCredit_amount"))
  @AttributeOverride(name = "percentage", column = @Column(name = "mediumTermCredit_percentage"))
  private DecisionFinancialPlan mediumTermCredit;

  @Embedded
  @AttributeOverride(name = "amount", column = @Column(name = "leasingCredit_amount"))
  @AttributeOverride(name = "percentage", column = @Column(name = "leasingCredit_percentage"))
  private DecisionFinancialPlan leasingCredit;

  @Embedded
  @AttributeOverride(name = "amount", column = @Column(name = "foreignCredit_amount"))
  @AttributeOverride(name = "percentage", column = @Column(name = "foreignCredit_percentage"))
  private DecisionFinancialPlan foreignCredit;

  @Embedded
  @AttributeOverride(name = "amount", column = @Column(name = "otherCredit_amount"))
  @AttributeOverride(name = "percentage", column = @Column(name = "otherCredit_percentage"))
  private DecisionFinancialPlan otherCredit;

  @Embedded
  @AttributeOverride(name = "amount", column = @Column(name = "endowment_amount"))
  @AttributeOverride(name = "percentage", column = @Column(name = "endowment_percentage"))
  private DecisionFinancialPlan endowment;

  @Embedded
  @AttributeOverride(name = "amount", column = @Column(name = "donation_amount"))
  @AttributeOverride(name = "percentage", column = @Column(name = "donation_percentage"))
  private DecisionFinancialPlan donation;

  @Embedded
  @AttributeOverride(name = "amount", column = @Column(name = "capitalIncrease_amount"))
  @AttributeOverride(name = "percentage", column = @Column(name = "capitalIncrease_percentage"))
  private DecisionFinancialPlan capitalIncrease;

  @Embedded
  @AttributeOverride(name = "amount", column = @Column(name = "localSupplierCredit_amount"))
  @AttributeOverride(name = "percentage", column = @Column(name = "localSupplierCredit_percentage"))
  private DecisionFinancialPlan localSupplierCredit;

  @Embedded
  @AttributeOverride(name = "amount", column = @Column(name = "foreignSupplierCredit_amount"))
  @AttributeOverride(name = "percentage", column = @Column(name = "foreignSupplierCredit_percentage"))
  private DecisionFinancialPlan foreignSupplierCredit;
}
