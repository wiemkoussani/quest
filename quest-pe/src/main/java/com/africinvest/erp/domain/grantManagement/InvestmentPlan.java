package com.africinvest.erp.domain.grantManagement;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class InvestmentPlan {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Embedded
  @AttributeOverride(name = "awardDecision", column = @Column(name = "land_awardDecision"))
  @AttributeOverride(name = "completed", column = @Column(name = "land_completed"))
  private ApprovedInvestmentPlan land;

  @Embedded
  @AttributeOverride(name = "awardDecision", column = @Column(name = "civilEngineeringExpenditure_awardDecision"))
  @AttributeOverride(name = "completed", column = @Column(name = "civilEngineeringExpenditure_completed"))
  private ApprovedInvestmentPlan civilEngineeringExpenditure;

  @Embedded
  @AttributeOverride(name = "awardDecision", column = @Column(name = "furnishingExpenditure_awardDecision"))
  @AttributeOverride(name = "completed", column = @Column(name = "furnishingExpenditure_completed"))
  private ApprovedInvestmentPlan furnishingExpenditure;

  @Embedded
  @AttributeOverride(name = "awardDecision", column = @Column(name = "importedEquipment_awardDecision"))
  @AttributeOverride(name = "completed", column = @Column(name = "importedEquipment_completed"))
  private ApprovedInvestmentPlan importedEquipment;

  @Embedded
  @AttributeOverride(name = "awardDecision", column = @Column(name = "localEquipment_awardDecision"))
  @AttributeOverride(name = "completed", column = @Column(name = "localEquipment_completed"))
  private ApprovedInvestmentPlan localEquipment;

  @Embedded
  @AttributeOverride(name = "awardDecision", column = @Column(name = "transportationEquipment_awardDecision"))
  @AttributeOverride(name = "completed", column = @Column(name = "transportationEquipment_completed"))
  private ApprovedInvestmentPlan transportationEquipment;

  @Embedded
  @AttributeOverride(name = "awardDecision", column = @Column(name = "approachAndMiscellaneousExpenses_awardDecision"))
  @AttributeOverride(name = "completed", column = @Column(name = "approachAndMiscellaneousExpenses_completed"))
  private ApprovedInvestmentPlan approachAndMiscellaneousExpenses;

  @Embedded
  @AttributeOverride(name = "awardDecision", column = @Column(name = "workingCapital_awardDecision"))
  @AttributeOverride(name = "completed", column = @Column(name = "workingCapital_completed"))
  private ApprovedInvestmentPlan workingCapital;
}
