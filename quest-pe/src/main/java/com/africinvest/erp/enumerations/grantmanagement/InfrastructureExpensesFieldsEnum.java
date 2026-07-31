package com.africinvest.erp.enumerations.grantmanagement;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum InfrastructureExpensesFieldsEnum {
  TOTAL_AMOUNT_OF_INFRASTRUCTURE_WORKS(2),
  STATE_COVERAGE_OF_INFRASTRUCTURE_EXPENSES(3),
  MAXIMUM_AMOUNT(5);

  private final int value;

}
