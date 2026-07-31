package com.africinvest.erp.dto.grantmanagement;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class FinancialPlanDto {
  private Long id;
  private DecisionFinancialPlanDto socialCapital;
  private DecisionFinancialPlanDto equityCapital;
  private DecisionFinancialPlanDto associatedCurrentAccounts;
  private DecisionFinancialPlanDto termCredit;
  private DecisionFinancialPlanDto shortTermCredit;
  private DecisionFinancialPlanDto mediumTermCredit;
  private DecisionFinancialPlanDto leasingCredit;
  private DecisionFinancialPlanDto foreignCredit;
  private DecisionFinancialPlanDto otherCredit;
  private DecisionFinancialPlanDto endowment;
  private DecisionFinancialPlanDto donation;
  private DecisionFinancialPlanDto capitalIncrease;
  private DecisionFinancialPlanDto localSupplierCredit;
  private DecisionFinancialPlanDto foreignSupplierCredit;
}
